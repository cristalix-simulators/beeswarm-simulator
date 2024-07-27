package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.token.AbstractToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractAbility extends AbstractToken {

    String localizedName;
    String description;
    AbilityType type;
    double duration;

    public AbstractAbility(String name, String localizedName, String description,
                           AbilityType type, double duration) {
        super(name, 15, TimeUnit.SECONDS);
        this.localizedName = localizedName;
        this.description = description;
        this.type = type;
        this.duration = duration;
    }

    public enum AbilityType {
        ATTACK,
        POLLEN,
        OTHER
    }

}
