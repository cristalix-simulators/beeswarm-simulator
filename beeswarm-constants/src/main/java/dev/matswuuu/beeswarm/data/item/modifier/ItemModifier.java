package dev.matswuuu.beeswarm.data.item.modifier;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.PassiveAbility;
import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.ItemCategory;
import dev.matswuuu.beeswarm.util.I18n;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.*;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class ItemModifier extends InventoryItem {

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
        return localizedName == null ? String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, id) : localizedName;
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
        characteristics.add(I18n.of(I18N.BEESWARM_ITEM_MODIFIER_TARGET_RARITY, String.format(I18NPattern.MODIFIER_RARITY, rarity.name())));
        return new ArrayList<List<String>>(){{
            add(characteristics);
        }};
    }

    @Override
    public long getAmount() {
        return 1;
    }

    @Override
    public String getImage() {
        return id;
    }

    @Override
    public ItemCategory getCategory() {
        return ItemCategory.MODIFIER;
    }

    public String getLocalizedLevelName() {
        return I18n.of(I18N.BEESWARM_ITEM_MODIFIER_NAME, getLocalizedName(), level);
    }

    public int getMaxLevel() {
        return rarity.getMaxLevel();
    }

}
