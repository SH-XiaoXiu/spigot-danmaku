package cn.xiuxius.mc.wsmessage.model;

/**
 * 直播礼物信息。
 */
public class CastGift {
    private String id;
    private String name;
    private Integer price;
    private Object count;
    private Integer repeatEnd;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Object getCount() {
        return count;
    }

    public void setCount(Object count) {
        this.count = count;
    }

    public Integer getRepeatEnd() {
        return repeatEnd;
    }

    public void setRepeatEnd(Integer repeatEnd) {
        this.repeatEnd = repeatEnd;
    }
}
