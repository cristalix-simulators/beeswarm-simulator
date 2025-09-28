package dev.matswuuu.beeswarm.item.sprinkler;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Sprinkler extends EquipableItem {

    public Sprinkler() {
        this.part = EquipmentKey.SPRINKLER;
    }

    @JsonIgnore
    List<SprinklerConstruction> constructions = new ArrayList<>();

}
