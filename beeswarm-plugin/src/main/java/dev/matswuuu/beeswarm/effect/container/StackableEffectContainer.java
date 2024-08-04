package dev.matswuuu.beeswarm.effect.container;

import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.PersistenceCreator;

import java.util.Map;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class StackableEffectContainer extends EffectContainer {

    final int maxAmount;

    @Builder.Default
    int amount = 1;

    @PersistenceCreator
    public StackableEffectContainer(String effectId, String texture,
                                    Map<Stats, Double> buffs, double duration,
                                    int maxAmount) {
        super(effectId, texture, buffs, duration);
        this.maxAmount = maxAmount;
    }

}
