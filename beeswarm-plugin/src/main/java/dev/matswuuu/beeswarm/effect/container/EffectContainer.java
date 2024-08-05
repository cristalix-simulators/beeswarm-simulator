package dev.matswuuu.beeswarm.effect.container;

import dev.matswuuu.beeswarm.mob.AbstractMob;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.beeswarm.user.data.Stats;
import io.netty.util.SuppressForbidden;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.bukkit.Effect;
import org.bukkit.entity.Entity;
import org.springframework.data.annotation.PersistenceCreator;

import java.util.Map;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EffectContainer {

    String effectId;
    String texture;
    @Builder.Default
    Map<Stats, Double> buffs = Map.of();
    double duration;

    @NonFinal
    long start;
    @NonFinal
    long end;

    @PersistenceCreator
    public EffectContainer(String effectId, String texture,
                           Map<Stats, Double> buffs, double duration) {
        this.effectId = effectId;
        this.texture = texture;
        this.buffs = buffs; // lombok builder moment
        this.duration = duration;
    }

    public void resetTime() {
        var current = System.currentTimeMillis();
        start = current;
        end = (long) (current + duration);
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= end;
    }

    public static abstract class EffectContainerBuilder<C extends EffectContainer, B extends EffectContainerBuilder<C, B>> {

        public B duration(double duration) {
            this.duration = duration * 1_000;
            return self();
        }

    }

}
