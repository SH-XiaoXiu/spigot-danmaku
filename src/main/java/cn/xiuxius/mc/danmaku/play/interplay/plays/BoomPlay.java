package cn.xiuxius.mc.danmaku.play.interplay.plays;

import cn.xiuxius.mc.danmaku.model.CastMessage;
import cn.xiuxius.mc.danmaku.play.interplay.Play;
import cn.xiuxius.mc.danmaku.play.interplay.PlayTrigger;
import cn.xiuxius.mc.danmaku.play.interplay.PlayTriggerType;
import org.bukkit.entity.Player;

public class BoomPlay implements Play {

    @Override
    public String getName() {
        return "boom";
    }

    @Override
    public PlayTrigger getTrigger() {
        return new PlayTrigger(PlayTriggerType.COMMAND, "fuck");
    }

    @Override
    public void execute(CastMessage message, Player target) {
        target.getWorld().createExplosion(target.getLocation(), 4.0f);
    }
}
