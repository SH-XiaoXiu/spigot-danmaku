package cn.xiuxius.mc.wsmessage.ws;

import cn.xiuxius.mc.wsmessage.WsMessagePlugin;
import cn.xiuxius.mc.wsmessage.handler.MessageHandler;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;

public class CastWebSocketServer extends WebSocketServer {

    private final String token;
    private final MessageHandler handler;
    private final WsMessagePlugin plugin;
    private boolean started = false;

    public CastWebSocketServer(int port, String token, WsMessagePlugin plugin) {
        super(new InetSocketAddress(port));
        this.token = token;
        this.plugin = plugin;
        this.handler = new MessageHandler(plugin);
        setReuseAddr(true);
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        // Token 认证：从 URL query param 中读取 ?token=xxx
        if (token != null && !token.isEmpty()) {
            String resource = handshake.getResourceDescriptor(); // e.g. "/?token=xxx"
            String queryToken = parseTokenParam(resource);
            if (!token.equals(queryToken)) {
                conn.close(4001, "Unauthorized");
                plugin.getLogger().warning("拒绝未授权的 WS 连接: " + conn.getRemoteSocketAddress());
                return;
            }
        }
        plugin.getLogger().info("弹幕客户端已连接: " + conn.getRemoteSocketAddress());
    }

    private String parseTokenParam(String resource) {
        if (resource == null) return null;
        int q = resource.indexOf('?');
        if (q < 0) return null;
        String query = resource.substring(q + 1);
        for (String param : query.split("&")) {
            String[] kv = param.split("=", 2);
            if (kv.length == 2 && "token".equals(kv[0])) {
                return kv[1];
            }
        }
        return null;
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        plugin.getLogger().info("弹幕客户端断开: " + conn.getRemoteSocketAddress()
                + " (code=" + code + ", reason=" + reason + ")");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        if (message.startsWith("[")) {
            handler.handle(message);
        } else {
            handler.handleLiveInfo(message);
        }
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        String addr = conn != null ? conn.getRemoteSocketAddress().toString() : "unknown";
        plugin.getLogger().warning("WS 错误 [" + addr + "]: " + ex.getMessage());
    }

    @Override
    public void onStart() {
        started = true;
        plugin.getLogger().info("WS 服务端启动成功，端口: " + getPort());
    }

    public boolean isStarted() {
        return started;
    }
}
