package dev.matswuuu.beeswarm.entity.amulet;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.xdark.clientapi.item.ItemStack;

public class Amulet extends AbstractArmorStandEntity<Amulet> {

    public Amulet(ItemStack texture) {
        this.width = 0.1F;
        this.height = 0.1F;
        this.texture = texture;
    }

    @Override
    public void create() {
        super.create();
        setScale(0.3);
    }

}
