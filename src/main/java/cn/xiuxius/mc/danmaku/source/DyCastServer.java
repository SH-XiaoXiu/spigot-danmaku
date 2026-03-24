package cn.xiuxius.mc.danmaku.source;

import cn.xiuxius.mc.danmaku.SpigotDanmaku;
import cn.xiuxius.mc.danmaku.api.MessageDispatcher;
import cn.xiuxius.mc.danmaku.api.MessageSource;
import cn.xiuxius.mc.danmaku.model.CastLiveInfo;
import cn.xiuxius.mc.danmaku.model.CastMessage;
import cn.xiuxius.mc.danmaku.model.CastMethod;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.Map;

/**
 * <a href="https://github.com/skmcj/dycast"> 基于 DyCast的 WebSocket 推送来源实现。</a>
 * <p>
 * 实现 {@link MessageSource}，负责：
 * <ul>
 *   <li>WebSocket 连接管理与 Token 认证</li>
 *   <li>将原始 JSON 解析为 {@link CastMessage} / {@link CastLiveInfo}</li>
 *   <li>将协议字符串适配为 {@link CastMethod} 枚举（来源层的实现细节）</li>
 *   <li>通过 {@link MessageDispatcher} 分发解析后的模型</li>
 * </ul>
 */
public class DyCastServer extends WebSocketServer implements MessageSource {

    private static final Gson GSON = new Gson();

    private static final Map<String, CastMethod> METHOD_MAP = Map.of(
            "WebcastChatMessage", CastMethod.CHAT,
            "WebcastGiftMessage", CastMethod.GIFT,
            "WebcastLikeMessage", CastMethod.LIKE,
            "WebcastMemberMessage", CastMethod.MEMBER,
            "WebcastSocialMessage", CastMethod.SOCIAL
    );

    private final String token;
    private final MessageDispatcher dispatcher;
    private final SpigotDanmaku plugin;
    private boolean started = false;

    public DyCastServer(int port, String token, SpigotDanmaku plugin, MessageDispatcher dispatcher) {
        super(new InetSocketAddress(port));
        this.token = token;
        this.plugin = plugin;
        this.dispatcher = dispatcher;
        setReuseAddr(true);
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        if (token != null && !token.isEmpty()) {
            String resource = handshake.getResourceDescriptor();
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
    public void onMessage(WebSocket conn, String raw) {
        try {
            if (raw.startsWith("[")) {
                JsonArray arr = GSON.fromJson(raw, JsonArray.class);
                for (JsonElement el : arr) {
                    JsonObject obj = el.getAsJsonObject();
                    CastMessage msg = GSON.fromJson(obj, CastMessage.class);
                    String methodStr = obj.has("method") && !obj.get("method").isJsonNull()
                            ? obj.get("method").getAsString() : null;
                    msg.setMethod(methodStr != null ? METHOD_MAP.getOrDefault(methodStr, CastMethod.UNKNOWN) : CastMethod.UNKNOWN);
                    dispatcher.dispatch(msg);
                }
            } else {
                CastLiveInfo info = GSON.fromJson(raw, CastLiveInfo.class);
                dispatcher.dispatchLiveInfo(info);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("消息解析失败: " + e.getMessage());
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

    @Override
    public boolean isRunning() {
        return started;
    }
}
