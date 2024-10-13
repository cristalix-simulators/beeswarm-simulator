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
    Map<Stats, Float> buffs = Map.of();
    double duration;
    boolean isRestoringDuration;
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
                           Map<Stats, Float> buffs,
                           double duration,
                           boolean isRestoringDuration,
                           long start,
                           long end) {
        this.effectId = effectId;
        this.texture = texture;
        this.localizedName = localizedName;
        this.buffs = buffs; // lombok builder moment
        this.duration = duration;
        this.isRestoringDuration = isRestoringDuration;
        this.shouldBeSaved = true;
        this.start = start;
        this.end = end;
    }

    public void resetTime() {
        start = System.currentTimeMillis();
        end = (long) (start + duration);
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
