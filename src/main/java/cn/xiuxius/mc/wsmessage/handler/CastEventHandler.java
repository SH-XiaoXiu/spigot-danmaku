package cn.xiuxius.mc.wsmessage.handler;

import cn.xiuxius.mc.wsmessage.WsMessagePlugin;
import cn.xiuxius.mc.wsmessage.api.MessageListener;
import cn.xiuxius.mc.wsmessage.model.CastLiveInfo;
import cn.xiuxius.mc.wsmessage.model.CastMessage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/**
 * 弹幕消息游戏逻辑处理器。
 * <p>
 * 实现 {@link MessageListener}，只关心游戏内的展示逻辑：
 * 读取配置模板、格式化消息、广播到服务器、播放提示音。
 * 不涉及任何原始数据解析和来源协议适配。
 */
public class CastEventHandler implements MessageListener {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private final WsMessagePlugin plugin;

    public CastEventHandler(WsMessagePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onChat(CastMessage message) {
        if (!plugin.getConfig().getBoolean("enable.chat", true)) return;
        String template = plugin.getConfig().getString("messages.chat", "&b[弹幕] &f{user}&7: &f{content}");
        String text = applyPlaceholders(template, userName(message), message.getContent() != null ? message.getContent() : "", null, null);
        Sound sound = parseSound("sounds.chat", "BLOCK_NOTE_BLOCK_PLING");
        broadcast(LEGACY.deserialize(text), sound);
    }

    @Override
    public void onGift(CastMessage message) {
        if (!plugin.getConfig().getBoolean("enable.gift", true)) return;
        if (message.getGift() == null) return;
        if (message.getGift().getRepeatEnd() != null && message.getGift().getRepeatEnd() == 0) return;
        String gift = message.getGift().getName() != null ? message.getGift().getName() : "礼物";
        String count = message.getGift().getCount() != null ? message.getGift().getCount().toString() : "1";
        String template = plugin.getConfig().getString("messages.gift", "&6[礼物] &f{user} &7送出了 &e{gift} x{count}");
        String text = applyPlaceholders(template, userName(message), null, gift, count);
        Sound sound = parseSound("sounds.gift", "ENTITY_PLAYER_LEVELUP");
        broadcast(LEGACY.deserialize(text), sound);
    }

    @Override
    public void onLike(CastMessage message) {
        if (!plugin.getConfig().getBoolean("enable.like", false)) return;
        String template = plugin.getConfig().getString("messages.like", "&c[点赞] &f{user} &7为主播点了赞");
        String text = applyPlaceholders(template, userName(message), null, null, null);
        broadcast(LEGACY.deserialize(text), null);
    }

    @Override
    public void onMember(CastMessage message) {
        if (!plugin.getConfig().getBoolean("enable.member", false)) return;
        String template = plugin.getConfig().getString("messages.member", "&a[进入] &f{user} &7进入了直播间");
        String text = applyPlaceholders(template, userName(message), null, null, null);
        broadcast(LEGACY.deserialize(text), null);
    }

    @Override
    public void onSocial(CastMessage message) {
        if (!plugin.getConfig().getBoolean("enable.social", false)) return;
        String template = plugin.getConfig().getString("messages.social", "&d[关注] &f{user} &7关注了主播");
        String text = applyPlaceholders(template, userName(message), null, null, null);
        broadcast(LEGACY.deserialize(text), null);
    }

    @Override
    public void onLiveInfo(CastLiveInfo info) {
        if (info == null || info.getRoomId() == null) return;
        String nickname = info.getNickname() != null ? info.getNickname() : "未知主播";
        String title = info.getTitle() != null ? info.getTitle() : "";
        String template = "&b[弹幕] &f已连接直播间：&e{nickname}"
                + (title.isEmpty() ? "" : " &7《{title}》");
        Component component = LEGACY.deserialize(
                template.replace("{nickname}", nickname).replace("{title}", title)
        );
        broadcast(component, null);
    }

    private void broadcast(Component component, Sound sound) {
        Bukkit.getServer().sendMessage(component);
        if (sound != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
            }
        }
    }

    private String applyPlaceholders(String template, String user, String content, String gift, String count) {
        return template
                .replace("{user}", user != null ? user : "")
                .replace("{content}", content != null ? content : "")
                .replace("{gift}", gift != null ? gift : "")
                .replace("{count}", count != null ? count : "");
    }

    private String userName(CastMessage message) {
        if (message.getUser() != null && message.getUser().getName() != null) return message.getUser().getName();
        return "匿名";
    }

    private Sound parseSound(String configKey, String defaultSound) {
        String soundName = plugin.getConfig().getString(configKey, defaultSound);
        try {
            return Sound.valueOf(soundName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
