package dev.matswuuu.beeswarm.mod.data.item.inventory.usable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RepeatableItem extends UsableItem {

    boolean enabled;

}
