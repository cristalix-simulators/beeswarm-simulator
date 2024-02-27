package org.matswuuu.hive.bee.token;

import lombok.Getter;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;

public interface Boost {
    double duration = 0;
    HashMap<Stats, Double> buffs = new HashMap<>();
    int max = 0;
    String texture = "";

    default double getDuration() {
        return duration;
    }

    default HashMap<Stats, Double> getBuffs() {
        return buffs;
    }

    default int getMax() {
        return max;
    }

    default String getTexture() {
        return texture;
    }

    default void activate(User user) {
        val effects = user.getEffects();
        val name = getTexture();

        effects.computeIfPresent(name, (k, v) -> v.update(user));
        effects.computeIfAbsent(name, k ->
                new Effect(name, getBuffs(), getDuration(), getMax()).update(user));

       new ModTransfer()
                .writeString(name)
                .writeString(name)
                .writeInt(effects.get(name).getAmount())
                .writeDouble(getDuration())
                .send("beeswarm:add_effect", user.getPlayer());
    }
}
