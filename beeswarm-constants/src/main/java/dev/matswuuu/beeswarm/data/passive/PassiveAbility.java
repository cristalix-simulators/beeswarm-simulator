package dev.matswuuu.beeswarm.data.passive;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum PassiveAbility {
    SOUL_ASCENDER(SoulAscenderData.class),

    GATHERING_FLAME(null),
    GATHERING_BUBBLE(null),

    GATHERING_WALK(null),
    FROST_WALK(null),
    GOO_FOOTSTEP(null);

    Class<?> dataClass;

    public String getLocalizedName() {
        return String.format(I18NPattern.PASSIVE_NAME, name());
    }

}
