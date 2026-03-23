package cn.xiuxius.mc.wsmessage.api;

import cn.xiuxius.mc.wsmessage.model.CastLiveInfo;
import cn.xiuxius.mc.wsmessage.model.CastMessage;

/**
 * 消息事件监听器接口（观察者模式）。
 * <p>
 * 所有回调均为 {@code default} 空实现，注册者只需覆盖关心的方法。
 * 所有回调在 Bukkit 主线程执行，无需手动调度。
 */
public interface MessageListener {
    /** 弹幕消息 */
    default void onChat(CastMessage message) {}
    /** 礼物消息 */
    default void onGift(CastMessage message) {}
    /** 点赞消息 */
    default void onLike(CastMessage message) {}
    /** 用户进入直播间 */
    default void onMember(CastMessage message) {}
    /** 关注消息 */
    default void onSocial(CastMessage message) {}
    /** 直播间信息更新 */
    default void onLiveInfo(CastLiveInfo liveInfo) {}
    /** 未识别的消息类型 */
    default void onUnknownMessage(CastMessage message) {}
}
