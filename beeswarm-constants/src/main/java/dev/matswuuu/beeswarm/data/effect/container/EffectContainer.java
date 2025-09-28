package dev.matswuuu.beeswarm.data.effect.container;

import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public class EffectContainer implements Stative {

    UUID id = UUID.randomUUID();
    String effectId;
    String localizedName;
    String texture;
    Map<String, Stat> buffs = Collections.emptyMap();
    double duration;
    boolean isRestoringDuration;
    boolean shouldBeSaved;

    @NonFinal
    long start;
    @NonFinal
    long end;

    @Override
    public Map<String, Stat> getStats() {
        return buffs;
    }

    public void resetTime() {
        start = System.currentTimeMillis();
        end = (long) (start + duration);
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= end;
    }

}
