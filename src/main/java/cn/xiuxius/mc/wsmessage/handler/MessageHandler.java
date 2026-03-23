package cn.xiuxius.mc.wsmessage.handler;

import cn.xiuxius.mc.wsmessage.WsMessagePlugin;
import cn.xiuxius.mc.wsmessage.model.DyLiveInfo;
import cn.xiuxius.mc.wsmessage.model.DyMessage;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class MessageHandler {

    private static final Gson GSON = new Gson();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private final WsMessagePlugin plugin;

    public MessageHandler(WsMessagePlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 处理从 WS 收到的原始 JSON 字符串（DyMessage 数组）
     */
    public void handle(String raw) {
        try {
            JsonElement el = GSON.fromJson(raw, JsonElement.class);
            if (el.isJsonArray()) {
                JsonArray arr = el.getAsJsonArray();
                for (JsonElement item : arr) {
                    DyMessage msg = GSON.fromJson(item, DyMessage.class);
                    dispatch(msg);
                }
            } else {
                DyMessage msg = GSON.fromJson(el, DyMessage.class);
                dispatch(msg);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("消息解析失败: " + e.getMessage());
        }
    }

    /**
     * 处理连接时发送的直播间信息（DyLiveInfo）
     */
    public void handleLiveInfo(String raw) {
        try {
            DyLiveInfo info = GSON.fromJson(raw, DyLiveInfo.class);
            if (info == null || info.roomId == null) return;
            String nickname = info.nickname != null ? info.nickname : "未知主播";
            String title = info.title != null ? info.title : "";
            String template = "&b[弹幕] &f已连接直播间：&e{nickname}"
                    + (title.isEmpty() ? "" : " &7《{title}》");
            Component component = LEGACY.deserialize(
                    template.replace("{nickname}", nickname).replace("{title}", title)
            );
            Bukkit.getScheduler().runTask(plugin, () -> broadcast(component, null));
        } catch (Exception e) {
            plugin.getLogger().warning("直播间信息解析失败: " + e.getMessage());
        }
    }

    private void dispatch(DyMessage msg) {
        if (msg == null || msg.method == null) return;

        String template = switch (msg.method) {
            case "WebcastChatMessage" -> formatChat(msg);
            case "WebcastGiftMessage" -> formatGift(msg);
            case "WebcastLikeMessage" -> formatLike(msg);
            case "WebcastMemberMessage" -> formatMember(msg);
            case "WebcastSocialMessage" -> formatSocial(msg);
            default -> null;
        };

        if (template == null) return;

        Sound sound = switch (msg.method) {
            case "WebcastChatMessage" -> Sound.valueOf(
                    plugin.getConfig().getString("sounds.chat", "BLOCK_NOTE_BLOCK_PLING"));
            case "WebcastGiftMessage" -> Sound.valueOf(
                    plugin.getConfig().getString("sounds.gift", "ENTITY_PLAYER_LEVELUP"));
            default -> null;
        };

        Component component = LEGACY.deserialize(template);
        Bukkit.getScheduler().runTask(plugin, () -> broadcast(component, sound));
    }

    private void broadcast(Component component, Sound sound) {
        Bukkit.getServer().sendMessage(component);
        if (sound != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
            }
        }
    }

    private String formatChat(DyMessage msg) {
        if (!plugin.getConfig().getBoolean("enable.chat", true)) return null;
        return applyPlaceholders(
                plugin.getConfig().getString("messages.chat", "&b[弹幕] &f{user}&7: &f{content}"),
                userName(msg), msg.content != null ? msg.content : "", null, null);
    }

    private String formatGift(DyMessage msg) {
        if (!plugin.getConfig().getBoolean("enable.gift", true)) return null;
        if (msg.gift == null) return null;
        if (msg.gift.repeatEnd != null && msg.gift.repeatEnd == 0) return null;
        String gift = msg.gift.name != null ? msg.gift.name : "礼物";
        String count = msg.gift.count != null ? msg.gift.count.toString() : "1";
        return applyPlaceholders(
                plugin.getConfig().getString("messages.gift", "&6[礼物] &f{user} &7送出了 &e{gift} x{count}"),
                userName(msg), null, gift, count);
    }

    private String formatLike(DyMessage msg) {
        if (!plugin.getConfig().getBoolean("enable.like", false)) return null;
        return applyPlaceholders(
                plugin.getConfig().getString("messages.like", "&c[点赞] &f{user} &7为主播点了赞"),
                userName(msg), null, null, null);
    }

    private String formatMember(DyMessage msg) {
        if (!plugin.getConfig().getBoolean("enable.member", false)) return null;
        return applyPlaceholders(
                plugin.getConfig().getString("messages.member", "&a[进入] &f{user} &7进入了直播间"),
                userName(msg), null, null, null);
    }

    private String formatSocial(DyMessage msg) {
        if (!plugin.getConfig().getBoolean("enable.social", false)) return null;
        return applyPlaceholders(
                plugin.getConfig().getString("messages.social", "&d[关注] &f{user} &7关注了主播"),
                userName(msg), null, null, null);
    }

    private String applyPlaceholders(String template, String user, String content, String gift, String count) {
        return template
                .replace("{user}", user != null ? user : "")
                .replace("{content}", content != null ? content : "")
                .replace("{gift}", gift != null ? gift : "")
                .replace("{count}", count != null ? count : "");
    }

    private String userName(DyMessage msg) {
        if (msg.user != null && msg.user.name != null) return msg.user.name;
        return "匿名";
    }
}
