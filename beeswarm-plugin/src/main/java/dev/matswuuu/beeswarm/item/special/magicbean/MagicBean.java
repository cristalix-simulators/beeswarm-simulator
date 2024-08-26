package dev.matswuuu.beeswarm.item.special.magicbean;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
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
public class MagicBean extends AbstractItem implements UsableItem {

    ProbabilityMap<String> sprouts;

    public static abstract class MagicBeanBuilder<C extends MagicBean, B extends MagicBeanBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B sprouts(Map<String, Double> sprouts) {
            this.sprouts = new ProbabilityMap<>(sprouts);
            return self();
        }

    }

}
