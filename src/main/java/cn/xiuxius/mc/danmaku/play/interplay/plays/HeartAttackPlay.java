package cn.xiuxius.mc.danmaku.play.interplay.plays;

import cn.xiuxius.mc.danmaku.model.CastMessage;
import cn.xiuxius.mc.danmaku.play.interplay.Play;
import cn.xiuxius.mc.danmaku.play.interplay.PlayTrigger;
import cn.xiuxius.mc.danmaku.play.interplay.PlayTriggerType;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class HeartAttackPlay implements Play {

    @Override
    public String getName() {
        return "heart-attack";
    }

    @Override
    public PlayTrigger getTrigger() {
        return new PlayTrigger(PlayTriggerType.GIFT, "小心心");
    }

    @Override
    public void execute(CastMessage message, Player target) {
        if (target.getHealth() <= 0) return;
        double damage = Math.min(1.0, target.getHealth());
        target.damage(damage);
        String userName = message.getUser() != null && message.getUser().getName() != null
                ? message.getUser().getName() : "匿名";
        Bukkit.getServer().broadcast(Component.text("§c[玩法:heart-attack] §f" + userName + " §7用小心心攻击了主播"));
    }
}
