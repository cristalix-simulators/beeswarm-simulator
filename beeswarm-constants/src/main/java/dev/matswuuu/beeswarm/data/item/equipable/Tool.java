package dev.matswuuu.beeswarm.data.item.equipable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Tool extends EquipableItem {

    String pattern;

    public Tool() {
        this.part = EquipmentKey.TOOL;
    }

}
