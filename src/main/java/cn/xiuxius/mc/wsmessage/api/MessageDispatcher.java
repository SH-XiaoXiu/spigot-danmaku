package cn.xiuxius.mc.wsmessage.api;

import cn.xiuxius.mc.wsmessage.WsMessagePlugin;
import cn.xiuxius.mc.wsmessage.model.CastLiveInfo;
import cn.xiuxius.mc.wsmessage.model.CastMessage;
import cn.xiuxius.mc.wsmessage.model.CastMethod;
import org.bukkit.Bukkit;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 消息事件总线。
 * <p>
 * 管理所有 {@link MessageListener} 的注册与分发。
 * 所有回调均通过 Bukkit 调度器在主线程执行，
 * 监听器无需关心线程安全问题。
 */
public class MessageDispatcher {
    private final WsMessagePlugin plugin;
    private final List<MessageListener> listeners = new CopyOnWriteArrayList<>();

    public MessageDispatcher(WsMessagePlugin plugin) {
        this.plugin = plugin;
    }

    /** 注册监听器 */
    public void register(MessageListener listener) {
        listeners.add(listener);
    }

    /** 注销监听器 */
    public void unregister(MessageListener listener) {
        listeners.remove(listener);
    }

    /**
     * 分发消息事件到所有监听器。
     * <p>
     * 根据 {@link CastMessage#method} 类型路由到对应的回调方法。
     */
    public void dispatch(CastMessage message) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            switch (message.getMethod()) {
                case CHAT   -> listeners.forEach(l -> l.onChat(message));
                case GIFT   -> listeners.forEach(l -> l.onGift(message));
                case LIKE   -> listeners.forEach(l -> l.onLike(message));
                case MEMBER -> listeners.forEach(l -> l.onMember(message));
                case SOCIAL -> listeners.forEach(l -> l.onSocial(message));
                default     -> listeners.forEach(l -> l.onUnknownMessage(message));
            }
        });
    }

    /** 分发直播间信息到所有监听器 */
    public void dispatchLiveInfo(CastLiveInfo liveInfo) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            listeners.forEach(l -> l.onLiveInfo(liveInfo));
        });
    }
}
