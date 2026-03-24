package cn.xiuxius.mc.danmaku.play.interplay;

/**
 * 玩法触发条件。
 *
 * @param type  触发类型（COMMAND 或 GIFT）
 * @param value 匹配值：COMMAND 为指令名（不含 /），GIFT 为礼物名称
 */
public record PlayTrigger(PlayTriggerType type, String value) {
}
