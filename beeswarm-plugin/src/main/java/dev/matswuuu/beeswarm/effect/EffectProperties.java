package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.Map;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectProperties {

    String id;
    String texture;
    String localizedName;
    Map<String, Stat> buffs;
    Duration duration;
    boolean restoringDuration;
    boolean shouldBeSaved;
    int maxAmount;

    public EffectContainer getEffectContainer() {
        var effect = new EffectContainer()
                .setEffectId(id)
                .setTexture(texture)
                .setLocalizedName(localizedName)
                .setBuffs(buffs)
                .setDuration(duration.toMillis())
                .setRestoringDuration(restoringDuration)
                .setShouldBeSaved(shouldBeSaved);
        effect.resetTime();
        return effect;
    }

}
