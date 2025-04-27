package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.stat.Stative;
import dev.matswuuu.beeswarm.user.data.Equipment;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Map;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class EquipableItem extends AbstractItem implements Equipable, Stative {

    @Builder.Default
    Map<String, Float> buffs = Map.of();

    abstract public Equipment getPart();

    @Override
    public int getItemId() {
        return getPart().getMaterial().id;
    }

    @Override
    public String getTextureValue() {
        return name;
    }

    @Override
    public Map<String, Float> getStats() {
        return buffs;
    }

}
