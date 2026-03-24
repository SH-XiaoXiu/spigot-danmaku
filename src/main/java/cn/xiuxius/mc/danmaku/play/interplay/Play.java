package cn.xiuxius.mc.danmaku.play.interplay;

import cn.xiuxius.mc.danmaku.model.CastMessage;
import org.bukkit.entity.Player;

/**
 * 互动玩法接口。
 * <p>
 * 每个玩法由唯一的 name 标识，通过触发条件匹配后执行游戏效果。
 */
public interface Play {

    /** 玩法唯一名称 */
    String getName();

    /** 触发条件 */
    PlayTrigger getTrigger();

    /** 执行游戏效果 */
    void execute(CastMessage message, Player target);
}
