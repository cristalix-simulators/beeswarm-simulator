package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.craftable.CraftableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;
import java.util.Set;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoostItem extends AbstractItem implements UsableItem, Effect {

    Map<Stats, Double> buffs;
    double duration;
    Set<String> unusable;

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }


    public static abstract class BoostItemBuilder<C extends BoostItem, B extends BoostItemBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B buffs(Map<Stats, Double> buffs) {
            this.buffs = buffs;
            super.characteristics(ItemUtil.getCharacteristics(buffs, true));
            return self();
        }

    }

}
