package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Builder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectContainer {

    String id;
    Map<Stats, Double> buffs;
    double duration;
    int max;
    String texture;

    @NonFinal
    long start;
    @NonFinal
    long end;

    public EffectContainer(Effect effect, String texture) {
        this.id = effect.getEffectId();
        this.buffs = effect.getBuffs();
        this.duration = effect.getDuration();
        this.max = effect.getMax();
        this.texture = texture;
    }

    public void resetTime() {
        this.start = System.currentTimeMillis();
        this.end = (long) (start + duration * 1_000);
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= end;
    }

}
