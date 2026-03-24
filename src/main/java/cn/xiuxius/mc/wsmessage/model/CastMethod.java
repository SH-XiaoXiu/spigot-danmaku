package cn.xiuxius.mc.wsmessage.model;

/**
 * 直播消息类型枚举。
 * <p>
 * 纯领域枚举，不编码任何协议字符串。
 * 协议字符串到枚举的适配由各来源实现层负责。
 */
public enum CastMethod {
    /**
     * 弹幕消息
     */
    CHAT,
    /**
     * 礼物消息
     */
    GIFT,
    /**
     * 点赞消息
     */
    LIKE,
    /**
     * 进入直播间
     */
    MEMBER,
    /**
     * 关注消息
     */
    SOCIAL,
    /**
     * 未知类型
     */
    UNKNOWN;

    public static CastMethod of(String method) {
        for (CastMethod value : values()) {
            if (value.name().equalsIgnoreCase(method)) {
                return value;
            }
        }
        return UNKNOWN;
    }

}
