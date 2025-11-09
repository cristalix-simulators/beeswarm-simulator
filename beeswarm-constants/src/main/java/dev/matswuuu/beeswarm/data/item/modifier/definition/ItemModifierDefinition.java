package dev.matswuuu.beeswarm.data.item.modifier.definition;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.EnumSet;
import java.util.Set;

@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class ItemModifierDefinition {

    String name;
    String texture;
    ModifierRarity rarity;
    Set<ModifierType> targetType = EnumSet.noneOf(ModifierType.class);
    Set<PassiveAbility> passives = EnumSet.noneOf(PassiveAbility.class);

    public abstract ItemModifier createBaseModifier(String name);

    public abstract ItemModifier createModifier(String name);

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
    }


}
