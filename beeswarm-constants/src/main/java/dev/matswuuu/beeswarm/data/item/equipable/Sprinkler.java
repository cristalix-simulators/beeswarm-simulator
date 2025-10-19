package dev.matswuuu.beeswarm.data.item.equipable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Sprinkler extends EquipableItem {

    public Sprinkler() {
        this.part = EquipmentKey.SPRINKLER;
    }

}
