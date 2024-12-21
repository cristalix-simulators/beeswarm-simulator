package dev.matswuuu.beeswarm.effect.container;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.PersistenceCreator;

import java.util.Map;

@ToString(callSuper = true)
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class StackableEffectContainer extends EffectContainer {

    int maxAmount;

    @PersistenceCreator
    public StackableEffectContainer(String effectId,
                                    String texture,
                                    String localizedName,
                                    Map<String, Float> buffs,
                                    double duration,
                                    boolean isRestoringDuration,
                                    long start,
                                    long end,
                                    int maxAmount) {
        super(effectId, texture, localizedName, buffs, duration, isRestoringDuration, start, end);
        this.maxAmount = maxAmount;
    }

}
