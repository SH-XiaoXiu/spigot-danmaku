package cn.xiuxius.mc.wsmessage.model;

/**
 * 统一直播消息模型。
 * <p>
 * 由来源实现层解析原始数据后构造，传递给 {@link cn.xiuxius.mc.wsmessage.api.MessageDispatcher} 分发。
 */
public class CastMessage {
    private String id;
    private CastMethod method;
    private CastUser user;
    private CastGift gift;
    private String content;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public CastMethod getMethod() {
        return method;
    }

    public void setMethod(CastMethod method) {
        this.method = method;
    }

    public CastUser getUser() {
        return user;
    }

    public void setUser(CastUser user) {
        this.user = user;
    }

    public CastGift getGift() {
        return gift;
    }

    public void setGift(CastGift gift) {
        this.gift = gift;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
