package cn.xiuxius.mc.wsmessage.model;

public class DyMessage {
    public String id;
    public String method;
    public CastUser user;
    public CastGift gift;
    public String content;

    public static class CastUser {
        public String id;
        public String name;
        public Integer gender;
    }

    public static class CastGift {
        public String id;
        public String name;
        public Integer price;
        public Object count;
        public Integer repeatEnd;
    }
}
