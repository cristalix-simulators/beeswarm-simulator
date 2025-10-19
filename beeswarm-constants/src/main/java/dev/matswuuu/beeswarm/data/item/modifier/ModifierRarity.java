package dev.matswuuu.beeswarm.data.item.modifier;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public enum ModifierRarity {
    COMMON(4),
    UNCOMMON(8),
    RARE(12),
    EPIC(16),
    LEGENDARY(20);

    int maxLevel;

    public String getLocalizedName() {
        return String.format(I18NPattern.MODIFIER_RARITY, name());
    }
}
