package dev.matswuuu.beeswarm.entity.amulet;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.xdark.clientapi.item.ItemStack;
import lombok.experimental.SuperBuilder;

@SuperBuilder
public class Amulet extends AbstractArmorStandEntity<Amulet> {

    @Override
    public void create() {
        super.create();
        setScale(0.3);
    }

}
