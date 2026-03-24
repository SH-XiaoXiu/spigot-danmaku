package cn.xiuxius.mc.wsmessage.play;

import cn.xiuxius.mc.wsmessage.model.CastMessage;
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
