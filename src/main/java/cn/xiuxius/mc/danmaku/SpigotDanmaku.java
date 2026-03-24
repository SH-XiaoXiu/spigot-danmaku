package cn.xiuxius.mc.danmaku;

import cn.xiuxius.mc.danmaku.api.MessageDispatcher;
import cn.xiuxius.mc.danmaku.play.danmaku.DanmakuPrintHandle;
import cn.xiuxius.mc.danmaku.play.interplay.*;
import cn.xiuxius.mc.danmaku.play.interplay.plays.BoomPlay;
import cn.xiuxius.mc.danmaku.play.interplay.plays.HeartAttackPlay;
import cn.xiuxius.mc.danmaku.play.interplay.plays.KillPlay;
import cn.xiuxius.mc.danmaku.source.DyCastServer;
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
public class SpigotDanmaku extends JavaPlugin {

    private DyCastServer wsServer;
    private MessageDispatcher dispatcher;
    private PlayManager playManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        dispatcher = new MessageDispatcher(this);
        dispatcher.register(new DanmakuPrintHandle(this));

        playManager = createPlayManager();
        dispatcher.register(new InterplayHandler(this, playManager));

        int port = getConfig().getInt("port", 8765);
        String token = getConfig().getString("token", "");
        wsServer = new DyCastServer(port, token, this, dispatcher);
        wsServer.start();

        getLogger().info("WsMessage 已启动，监听端口 " + port);
    }

    private PlayManager createPlayManager() {
        PlayManager manager = new PlayManager();
        manager.register(new KillPlay());
        manager.register(new BoomPlay());
        manager.register(new HeartAttackPlay());
        return manager;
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
            sender.sendMessage("用法: /wsmessage <reload|status|play>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                stopWsServer();
                reloadConfig();
                dispatcher = new MessageDispatcher(this);
                dispatcher.register(new DanmakuPrintHandle(this));
                playManager = createPlayManager();
                dispatcher.register(new InterplayHandler(this, playManager));
                int port = getConfig().getInt("port", 8765);
                String token = getConfig().getString("token", "");
                wsServer = new DyCastServer(port, token, this, dispatcher);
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
            case "play" -> handlePlayCommand(sender, args);
            default -> sender.sendMessage("未知子命令，用法: /wsmessage <reload|status|play>");
        }
        return true;
    }

    private void handlePlayCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§c用法: /wsmessage play <list|all|玩法名> [on|off]");
            return;
        }

        if (args[1].equalsIgnoreCase("list")) {
            sender.sendMessage("§b已注册玩法:");
            for (Play play : playManager.getAllPlays()) {
                String status = playManager.isEnabled(play.getName()) ? "§a启用" : "§c禁用";
                PlayTrigger trigger = play.getTrigger();
                String triggerInfo = switch (trigger.type()) {
                    case COMMAND -> "指令 /" + trigger.value();
                    case GIFT -> "礼物 " + trigger.value();
                };
                sender.sendMessage("§7  " + play.getName() + " §7(" + triggerInfo + ") §8- " + status);
            }
            return;
        }

        if (args.length < 3) {
            sender.sendMessage("§c用法: /wsmessage play <all|玩法名> <on|off>");
            return;
        }

        boolean enable;
        if (args[2].equalsIgnoreCase("on")) {
            enable = true;
        } else if (args[2].equalsIgnoreCase("off")) {
            enable = false;
        } else {
            sender.sendMessage("§c请使用 on 或 off");
            return;
        }

        if (args[1].equalsIgnoreCase("all")) {
            playManager.setAllEnabled(enable);
            sender.sendMessage("§a已将所有玩法设为" + (enable ? "§a启用" : "§c禁用"));
        } else {
            String name = args[1];
            if (playManager.getPlay(name) == null) {
                sender.sendMessage("§c未找到玩法: " + name);
                sender.sendMessage("§7使用 /wsmessage play list 查看所有玩法");
                return;
            }
            playManager.setEnabled(name, enable);
            sender.sendMessage("§a玩法 §f" + name + " §a已" + (enable ? "启用" : "禁用"));
        }
    }
}
