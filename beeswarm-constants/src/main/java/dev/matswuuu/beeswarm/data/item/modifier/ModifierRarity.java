package dev.matswuuu.beeswarm.data.item.modifier;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum ModifierRarity {
    COMMON(8),
    UNCOMMON(30),
    RARE(60),
    EPIC(120),
    LEGENDARY(250);

    int maxLevel;

    public String getLocalizedName() {
        return String.format(I18NPattern.MODIFIER_RARITY, name());
    }
}
