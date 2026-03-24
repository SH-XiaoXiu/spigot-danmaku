package cn.xiuxius.mc.danmaku.play.interplay;

import cn.xiuxius.mc.danmaku.SpigotDanmaku;
import cn.xiuxius.mc.danmaku.api.MessageListener;
import cn.xiuxius.mc.danmaku.model.CastMessage;
import cn.xiuxius.mc.danmaku.model.CastMethod;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * 玩法事件处理器。
 * <p>
 * 监听 CHAT 和 GIFT 事件，匹配已注册的玩法并执行。
 */
public class InterplayHandler implements MessageListener {

    private final SpigotDanmaku plugin;
    private final PlayManager playManager;

    public InterplayHandler(SpigotDanmaku plugin, PlayManager playManager) {
        this.plugin = plugin;
        this.playManager = playManager;
    }

    @Override
    public void onChat(CastMessage message) {
        if (message.getMethod() != CastMethod.CHAT) return;
        String content = message.getContent();
        if (content == null || !content.startsWith("/")) return;

        // 提取指令名（去掉 / 及后面的参数）
        String command = content.substring(1);
        int spaceIndex = command.indexOf(' ');
        if (spaceIndex > 0) {
            command = command.substring(0, spaceIndex);
        }

        Player target = getTargetPlayer();
        if (target == null) return;

        for (Play play : playManager.getAllPlays()) {
            PlayTrigger trigger = play.getTrigger();
            if (trigger.type() == PlayTriggerType.COMMAND
                    && trigger.value().equalsIgnoreCase(command)
                    && playManager.isEnabled(play.getName())) {
                play.execute(message, target);
            }
        }
    }

    @Override
    public void onGift(CastMessage message) {
        if (message.getMethod() != CastMethod.GIFT) return;
        if (message.getGift() == null) return;

        String giftName = message.getGift().getName();
        if (giftName == null) return;

        // 获取礼物数量
        int count = 1;
        if (message.getGift().getCount() != null) {
            try {
                count = Integer.parseInt(message.getGift().getCount().toString());
            } catch (NumberFormatException ignored) {
            }
        }

        Player target = getTargetPlayer();
        if (target == null) return;

        for (Play play : playManager.getAllPlays()) {
            PlayTrigger trigger = play.getTrigger();
            if (trigger.type() == PlayTriggerType.GIFT
                    && trigger.value().equals(giftName)
                    && playManager.isEnabled(play.getName())) {
                for (int i = 0; i < count; i++) {
                    if (target.isDead()) break;
                    play.execute(message, target);
                }
            }
        }
    }

    private Player getTargetPlayer() {
        String targetName = plugin.getConfig().getString("target-player", "");
        if (targetName.isEmpty()) return null;
        Player target = Bukkit.getPlayer(targetName);
        return (target != null && target.isOnline()) ? target : null;
    }
}
