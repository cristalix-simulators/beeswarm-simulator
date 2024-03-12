package org.matswuuu.hive.bee.token;

import lombok.val;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.EnumMap;
import java.util.Map;

public interface Boost {
    double duration = 0;
    Map<Stats, Double> buffs = new EnumMap<>(Stats.class);
    int max = 0;
    String texture = "";

    default double getDuration() {
        return duration;
    }

    default Map<Stats, Double> getBuffs() {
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
//
//        effects.computeIfPresent(name, (k, v) -> v.update(user));
//        effects.computeIfAbsent(name, k ->
//                new EffectContainer(name, getBuffs(), getDuration(), getMax()).update(user));

       new ModTransfer()
                .writeString(name)
                .writeString(name)
                .writeInt(effects.get(name).getAmount())
                .writeDouble(getDuration())
                .send("bss:add_effect", user.getPlayer());
    }
}
