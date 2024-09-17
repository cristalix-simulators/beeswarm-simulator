package dev.matswuuu.beeswarm.effect.container;

import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;

import java.util.Map;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EffectContainer {

    String effectId;
    String localizedName;
    String texture;
    @Builder.Default
    Map<Stats, Double> buffs = Map.of();
    double duration;
    @Transient
    boolean shouldBeSaved;

    @NonFinal
    long start;
    @NonFinal
    long end;

    @PersistenceCreator
    public EffectContainer(String effectId,
                           String texture,
                           String localizedName,
                           Map<Stats, Double> buffs,
                           double duration,
                           long start,
                           long end) {
        this.effectId = effectId;
        this.texture = texture;
        this.localizedName = localizedName;
        this.buffs = buffs; // lombok builder moment
        this.duration = duration;
        this.shouldBeSaved = true;
        this.start = start;
        this.end = end;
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
