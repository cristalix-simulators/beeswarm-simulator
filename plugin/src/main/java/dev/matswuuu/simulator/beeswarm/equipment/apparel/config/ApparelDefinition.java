package dev.matswuuu.simulator.beeswarm.equipment.apparel.config;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.Apparel;
import dev.matswuuu.simulator.beeswarm.equipment.config.EquipmentDefinition;
import dev.matswuuu.simulator.game.GameObject;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ApparelDefinition extends EquipmentDefinition {

    @NotNull
    private EquipmentType equipmentType;

    @Override
    public EquipmentType getEquipmentType() {
        return equipmentType;
    }

    @AssertTrue(message = "Apparel cannot be of equipment type TOOL or SPRINKLER")
    public boolean isApparelType() {
        return equipmentType != EquipmentType.TOOL && equipmentType != EquipmentType.SPRINKLER;
    }

    @Override
    public boolean supports(GameObject object) {
        if (!(object instanceof Apparel)) {
            return false;
        }
        return super.supports(object);
    }

}
