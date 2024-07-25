package dev.matswuuu.beeswarm.effect;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectContainer {

    final String name;
    final Collection<String> textures;
    final Effect effect;
// start time for boost item
    long start;
    long end;
    int amount;

    public EffectContainer(Collection<String> textures, Effect effect) {
        this.name = effect.getEffectId();
        this.textures = textures;
        this.effect = effect;
        resetTime();
    }

    public EffectContainer(String texture, Effect effect) {
        this(Set.of(texture), effect);
    }

    public void resetTime() {
        this.start = System.currentTimeMillis();
        this.end = (long) (start + effect.getDuration() * 1_000);
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= end;
    }

}
