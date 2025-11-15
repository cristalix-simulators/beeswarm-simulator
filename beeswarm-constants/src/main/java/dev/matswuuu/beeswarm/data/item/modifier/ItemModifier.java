package dev.matswuuu.beeswarm.data.item.modifier;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.ItemCategory;
import dev.matswuuu.beeswarm.data.rare.Rarifiable;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.util.I18n;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.*;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class ItemModifier extends InventoryItem implements Rarifiable {

    public static final float STAT_MULTIPLIER = 1.02F;

    // Name is unique for each modifier. Because of this
    // we need to store a config key of an item for deserialization
    String id;
//    Set<ModifierType> targetType = EnumSet.noneOf(ModifierType.class);
    ModifierRarity rarity;
    Set<PassiveAbility> passives = EnumSet.noneOf(PassiveAbility.class);

    @NonFinal
    int level = 1;

    @Override
    public String getLocalizedName() {
        return localizedName == null ? String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, texture) : localizedName;
    }

    @Override
    public String getDescription() {
        return "";
    }

    @Override
    public List<List<String>> getCharacteristics() {
        val characteristics = new ArrayList<String>();
        characteristics.add(I18n.of(I18N.BEESWARM_ITEM_MODIFIER_LEVEL, level));
//        for (val targetType : targetType) {
//            characteristics.add(I18n.of(I18N.BEESWARM_ITEM_MODIFIER_TARGET_TYPE, String.format(I18NPattern.MODIFIER_TYPE, targetType.name())));
//        }
        characteristics.add(I18n.of(I18N.BEESWARM_ITEM_MODIFIER_TARGET_RARITY, rarity.getLocalizedName()));
        return new ArrayList<List<String>>(){{
            add(characteristics);
        }};
    }

    @Override
    public long getAmount() {
        return 1;
    }

    @Override
    public ItemCategory getCategory() {
        return ItemCategory.MODIFIER;
    }

    @Override
    public Rarity _getRarity() {
        switch (rarity) {
            case COMMON:
                return Rarity.COMMON;
            case UNCOMMON:
                return Rarity.UNCOMMON;
            case RARE:
                return Rarity.RARE;
            case EPIC:
                return Rarity.EPIC;
            case LEGENDARY:
                return Rarity.LEGENDARY;
            default:
                throw new IllegalStateException("Unknown rarity " + rarity);
        }
    }

    public int getMaxLevel() {
        return rarity.getMaxLevel();
    }

}
