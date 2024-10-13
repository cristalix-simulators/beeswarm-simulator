package dev.matswuuu.beeswarm.item.craftable;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class CraftableItem extends AbstractItem implements InventoryItem {

}
