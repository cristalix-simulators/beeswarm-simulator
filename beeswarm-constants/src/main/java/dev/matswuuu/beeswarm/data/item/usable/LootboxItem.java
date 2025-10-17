package dev.matswuuu.beeswarm.data.item.usable;

import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.ItemCategory;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.reward.Reward;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LootboxItem extends InventoryItem implements UsableItem {

    Set<? extends AbstractReward> rewards;

    @Override
    public ItemCategory getCategory() {
        return ItemCategory.MODIFIER;
    }

}
