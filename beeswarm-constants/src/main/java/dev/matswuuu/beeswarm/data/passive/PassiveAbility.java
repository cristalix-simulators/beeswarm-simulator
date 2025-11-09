package dev.matswuuu.beeswarm.data.passive;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum PassiveAbility {
    SOUL_ASCENDER,

    GATHERING_FLAME,
    GATHERING_BUBBLE,

    GATHERING_WALK,
    FROST_WALK,
    GOO_FOOTSTEP;

    Class<? extends PassiveAbilityData> dataClass;

    PassiveAbility(Class<? extends PassiveAbilityData> dataClass) {
        this.dataClass = dataClass;
    }

    PassiveAbility() {
        this(PassiveAbilityData.class);
    }

    public String getLocalizedName() {
        return String.format(I18NPattern.PASSIVE_NAME, name());
    }

}
