package dev.matswuuu.beeswarm.mod.service.equipment;

import dev.matswuuu.beeswarm.mod.data.equipment.Equipable;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EquipmentService {

    Map<String, Equipable> equipment = new HashMap<>();

    public void updateEquipment(Equipable equipable) {

    }

}
