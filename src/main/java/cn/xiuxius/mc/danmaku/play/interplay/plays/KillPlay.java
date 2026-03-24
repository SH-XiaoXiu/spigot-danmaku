package cn.xiuxius.mc.danmaku.play.interplay.plays;

import cn.xiuxius.mc.danmaku.model.CastMessage;
import cn.xiuxius.mc.danmaku.play.interplay.Play;
import cn.xiuxius.mc.danmaku.play.interplay.PlayTrigger;
import cn.xiuxius.mc.danmaku.play.interplay.PlayTriggerType;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class KillPlay implements Play {

    @Override
    public String getName() {
        return "kill";
    }

    @Override
    public PlayTrigger getTrigger() {
        return new PlayTrigger(PlayTriggerType.COMMAND, "kill");
    }

    @Override
    public void execute(CastMessage message, Player target) {
        if (target.getHealth() <= 0) return;
        target.playSound(target.getLocation(), Sound.ENTITY_PLAYER_DEATH, 1.0f, 1.0f);
        target.setHealth(0);
        String userName = message.getUser() != null && message.getUser().getName() != null
                ? message.getUser().getName() : "匿名";
        Bukkit.getServer().broadcast(Component.text("§c[玩法:kill] §f" + userName + " §7击杀了主播"));
    }
}
