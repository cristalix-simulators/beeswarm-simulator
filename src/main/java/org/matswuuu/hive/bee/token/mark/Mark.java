package org.matswuuu.hive.bee.token.mark;

import lombok.val;
import org.bukkit.Location;
import org.bukkit.Material;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.hive.bee.token.Effect;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

public abstract class Mark extends Ability {
    public Mark(String name) {
        super(name, AbilityType.POLLEN, 7);
    }

    @Override
    public void activate(User user, Bee bee, Location loc) {
        val mid = Field.getMid(loc);
        if (mid == null) return;

        val effects = user.getEffects();
        effects.computeIfPresent(this, (k, v) -> v.update(user));
        effects.computeIfAbsent(this, k ->
                new Effect(Stats.POLLEN, 0.5, 3).update(user));

        val effect = effects.get(this);

        val l1 = new Location(mid.getWorld(), mid.getX() + effect.getAmount(), mid.getY(), mid.getZ() + effect.getAmount());
        val l2 = new Location(mid.getWorld(), mid.getX() - effect.getAmount(), mid.getY(), mid.getZ() - effect.getAmount());

        l1.getBlock().setType(Material.STONE);
        l2.getBlock().setType(Material.STONE);

        new ModTransfer()
                .writeInt(mid.getBlockX())
                .writeInt(mid.getBlockY() + 1)
                .writeInt(mid.getBlockZ())
                .writeInt(effect.getAmount())
                .send("beeswarm:create_mark", user.getPlayer());
    }
}
