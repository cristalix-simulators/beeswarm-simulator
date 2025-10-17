package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.entity.token.AbstractToken;
import dev.matswuuu.beeswarm.util.probability.Probable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractAbility extends AbstractToken implements Probable {

    String sound;
    String localizedName;
    AbilityType type;
    double duration;

    @NonFinal
    double probability;
    @NonFinal
    boolean tokenSpawned;

    public String getLocalizedName() {
        return I18NPattern.BEE_ABILITY_LOCALIZED_NAME_PATTERN.formatted(name);
    }

    public Duration getDuration0() {
        return Duration.ofMillis((long) (duration * 1000));
    }

    @Override
    public boolean canCollect(UUID playerId) {
        return super.canCollect(playerId) && tokenSpawned;
    }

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

    }

}
