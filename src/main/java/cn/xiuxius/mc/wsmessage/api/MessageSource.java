package cn.xiuxius.mc.wsmessage.api;

/**
 * 消息来源接口。
 * <p>
 * 所有消息来源（WebSocket、HTTP 等）都需要实现此接口。
 * 来源实现负责将原始协议数据解析为 Java 模型后,
 * 通过 {@link MessageDispatcher} 分发。
 */
public interface MessageSource {
    /** 启动消息来源 */
    void start() throws Exception;
    /** 停止消息来源 */
    void stop() throws Exception;
    /** 是否正在运行 */
    boolean isRunning();
}
