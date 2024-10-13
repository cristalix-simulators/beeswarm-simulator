package dev.matswuuu.beeswarm.effect.container;

import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.PersistenceCreator;

import java.util.Map;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class StackableEffectContainer extends EffectContainer {

    int maxAmount;

    @PersistenceCreator
    public StackableEffectContainer(String effectId,
                                    String texture,
                                    String localizedName,
                                    Map<Stats, Float> buffs,
                                    double duration,
                                    boolean isRestoringDuration,
                                    long start,
                                    long end,
                                    int maxAmount) {
        super(effectId, texture, localizedName, buffs, duration, isRestoringDuration, start, end);
        this.maxAmount = maxAmount;
    }

}
