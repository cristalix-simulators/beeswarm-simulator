package org.matswuuu.hive.bee.abilities;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.token.AbstractToken;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractAbility extends AbstractToken {

    String localizedName;
    AbilityType type;
    double duration;

    public AbstractAbility(String name, String localizedName, AbilityType type, double duration) {
        super(name, 5, TimeUnit.SECONDS);
        this.localizedName = localizedName;
        this.type = type;
        this.duration = duration;
    }

    public enum AbilityType {
        ATTACK,
        POLLEN,
        OTHER
    }

}
