package dev.matswuuu.beeswarm.data.item.inventoriable;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryItem extends AbstractItem implements Inventoriable {

}
