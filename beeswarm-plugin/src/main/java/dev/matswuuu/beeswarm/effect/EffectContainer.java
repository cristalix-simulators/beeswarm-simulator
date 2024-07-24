package dev.matswuuu.beeswarm.effect;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectContainer {

    final Effect effect;
    final String texture;
// start time for boost item
    long start;
    long end;
    int amount;

    public EffectContainer(Effect effect, String texture) {
        this.effect = effect;
        this.texture = texture;

        resetTime();
    }

    public void resetTime() {
        this.start = System.currentTimeMillis();
        this.end = (long) (start + effect.getDuration() * 1_000);
    }

}
