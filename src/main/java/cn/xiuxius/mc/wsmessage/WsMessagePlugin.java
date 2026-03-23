package cn.xiuxius.mc.wsmessage;

import cn.xiuxius.mc.wsmessage.api.MessageDispatcher;
import cn.xiuxius.mc.wsmessage.handler.CastEventHandler;
import cn.xiuxius.mc.wsmessage.ws.CastWebSocketServer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * WsMessage Bukkit 插件主类。
 * <p>
 * 组装层：创建 {@link MessageDispatcher}，注册处理器，启动消息来源。
 */
public class WsMessagePlugin extends JavaPlugin {

    private CastWebSocketServer wsServer;
    private MessageDispatcher dispatcher;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        dispatcher = new MessageDispatcher(this);
        dispatcher.register(new CastEventHandler(this));

        int port = getConfig().getInt("port", 8765);
        String token = getConfig().getString("token", "");
        wsServer = new CastWebSocketServer(port, token, this, dispatcher);
        wsServer.start();

        getLogger().info("WsMessage 已启动，监听端口 " + port);
    }

    @Override
    public void onDisable() {
        stopWsServer();
        getLogger().info("WsMessage 已关闭");
    }

    private void stopWsServer() {
        if (wsServer != null) {
            try {
                wsServer.stop(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            wsServer = null;
        }
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String @NonNull [] args) {
        if (!command.getName().equalsIgnoreCase("wsmessage")) return false;

        if (args.length == 0) {
            sender.sendMessage("用法: /wsmessage <reload|status>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                stopWsServer();
                reloadConfig();
                dispatcher = new MessageDispatcher(this);
                dispatcher.register(new CastEventHandler(this));
                int port = getConfig().getInt("port", 8765);
                String token = getConfig().getString("token", "");
                wsServer = new CastWebSocketServer(port, token, this, dispatcher);
                wsServer.start();
                sender.sendMessage("§aWsMessage 配置已重载，WS 服务已重启");
            }
            case "status" -> {
                boolean running = wsServer != null && wsServer.isRunning();
                int port = getConfig().getInt("port", 8765);
                sender.sendMessage("§bWsMessage 状态: " + (running ? "§a运行中" : "§c已停止")
                        + " §7(端口: " + port + ", 连接数: "
                        + (running ? wsServer.getConnections().size() : 0) + ")");
            }
            default -> sender.sendMessage("未知子命令，用法: /wsmessage <reload|status>");
        }
        return true;
    }
}
