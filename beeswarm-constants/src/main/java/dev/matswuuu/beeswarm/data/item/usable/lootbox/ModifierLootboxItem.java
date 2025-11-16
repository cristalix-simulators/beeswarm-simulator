package dev.matswuuu.beeswarm.data.item.usable.lootbox;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.ItemCategory;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.data.item.usable.UsableItem;
import dev.matswuuu.beeswarm.data.rare.Rarifiable;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.util.I18n;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ModifierLootboxItem extends LootboxItem implements Rarifiable {

    String color;
    ModifierRarity modifierRarity;

    @Override
    public ItemCategory getCategory() {
        return ItemCategory.MODIFIER;
    }

    @Override
    public List<List<String>> getCharacteristics() {
        val characteristics = new ArrayList<String>();
        characteristics.add(I18n.of(I18N.BEESWARM_ITEM_LOOTBOX_MODIFIER_COLOR, String.format(I18NPattern.MODIFIER_COLOR, color)));
        characteristics.add(I18n.of(I18N.BEESWARM_ITEM_LOOTBOX_MODIFIER_RARITY, modifierRarity.getLocalizedName()));
        return Collections.singletonList(characteristics);
    }

    @Override
    public Rarity _getRarity() {
        switch (modifierRarity) {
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
                throw new IllegalStateException("Unknown rarity " + modifierRarity);
        }
    }

}
