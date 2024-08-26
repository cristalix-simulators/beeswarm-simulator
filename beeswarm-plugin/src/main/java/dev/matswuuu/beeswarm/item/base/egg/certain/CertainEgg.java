package dev.matswuuu.beeswarm.item.base.egg.certain;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CertainEgg extends AbstractItem implements InventoryItem {

    String beeType;

    public static abstract class CertainEggBuilder<C extends CertainEgg, B extends CertainEggBuilder<C, B>>
            extends AbstractItem.AbstractItemBuilder<C, B> {

        public B localizedName(String localizedName) {
            super.localizedName(ItemUtil.getLocalizedName(localizedName));
            super.inventoryLocalizedName(ItemUtil.getInventoryLocalizedName(localizedName));
            return self();
        }

    }

}
