package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.entity.token.AbstractToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;

import java.util.concurrent.TimeUnit;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractAbility extends AbstractToken {

    String sound;
    String localizedName;
    String description;
    AbilityType type;
    double duration;

    @NonFinal
    boolean canCollect;

    public enum AbilityType {
        ATTACK,
        POLLEN,
        OTHER
    }

    public static abstract class AbstractAbilityBuilder<C extends AbstractAbility, B extends AbstractAbilityBuilder<C, B>>
            extends AbstractToken.AbstractTokenBuilder<C, B> {

        public AbstractAbilityBuilder() {
            expireAfter(TimeUnit.SECONDS.toMillis(15));
        }

        public B name(String name) {
            super.name(name);
            this.localizedName = I18NPattern.BEE_ABILITY_LOCALIZED_NAME_PATTERN.formatted(name);
            this.description = I18NPattern.BEE_ABILITY_DESCRIPTION_PATTERN.formatted(name);
            return self();
        }

    }

}
