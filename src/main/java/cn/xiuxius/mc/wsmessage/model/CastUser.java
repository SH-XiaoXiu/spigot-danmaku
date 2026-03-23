package cn.xiuxius.mc.wsmessage.model;

/**
 * 直播用户信息。
 */
public class CastUser {
    private String id;
    private String name;
    private Integer gender;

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

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }
}
