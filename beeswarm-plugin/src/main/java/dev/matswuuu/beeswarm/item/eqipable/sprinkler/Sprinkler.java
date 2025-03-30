package dev.matswuuu.beeswarm.item.eqipable.sprinkler;

import dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.EquipableItem;
import dev.matswuuu.beeswarm.user.data.Equipment;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.*;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprinkler extends EquipableItem {

    List<SprinklerConstruction> constructions = new ArrayList<>();

    @Override
    public Equipment getPart() {
        return Equipment.SPRINKLER;
    }

}
