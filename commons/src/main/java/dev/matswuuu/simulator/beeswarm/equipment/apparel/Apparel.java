package dev.matswuuu.simulator.beeswarm.equipment.apparel;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Apparel extends Equipment {

    public static final String TYPE = "apparel";

    @SerializedName("equipmentType")
    private EquipmentType equipmentType;

    @Override
    public EquipmentType getEquipmentType() {
        return equipmentType;
    }

}
