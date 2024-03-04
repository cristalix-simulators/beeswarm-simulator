package org.matswuuu.hive.bee.token.mark;

import lombok.val;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.hive.bee.token.Effect;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;

public class PollenMark extends Ability {
    public PollenMark() {
        super("Пыльцевая метка", AbilityType.POLLEN, 7);
    }

    @Override
    public void activate(User user, Bee bee, Location loc) {
//        val mid = Field.getMid(loc);
//        if (mid == null) return;
//
//        val effects = user.getEffects();
//        effects.computeIfPresent(texture, (k, v) -> v.update(user));
//        effects.computeIfAbsent(texture, k ->
//                new Effect(texture, new HashMap<Stats, Double>() {{
//                    put(Stats.POLLEN, 0.0);
//                }}, duration, 3).update(user)
//        );
//
//        val effect = effects.get(texture);
//
//        new ModTransfer()
//                .writeInt(mid.getBlockX())
//                .writeInt(mid.getBlockY() + 1)
//                .writeInt(mid.getBlockZ())
//                .writeInt(effect.getAmount())
//                .send("beeswarm:create_mark", user.getPlayer());
    }

//    public static void onEnter(Player player, ModTransfer data) {
//        val user = User.getUser(player);
//        val stats = user.getStats();
//        val effect = user.getEffects().get("pollenmark");
//        if (effect == null) return;
//
//        val value = data.readBoolean() ? 0.5 : -0.5;
//        stats.replace(Stats.POLLEN, stats.get(Stats.POLLEN) + value);
//    }
}
