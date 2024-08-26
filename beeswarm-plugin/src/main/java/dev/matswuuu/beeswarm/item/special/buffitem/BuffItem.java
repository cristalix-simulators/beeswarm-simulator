package dev.matswuuu.beeswarm.item.special.buffitem;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.item.shopitem.tool.Tool;
import dev.matswuuu.beeswarm.user.data.Equipment;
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

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuffItem extends AbstractItem implements UsableItem, Effect {

    Map<Stats, Double> buffs;
    double duration;

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }

    public static abstract class BuffItemBuilder<C extends BuffItem, B extends BuffItemBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B buffs(Map<Stats, Double> buffs) {
            this.buffs = buffs;
            super.characteristics(ItemUtil.getCharacteristics(buffs, true));
            return self();
        }

    }

}
