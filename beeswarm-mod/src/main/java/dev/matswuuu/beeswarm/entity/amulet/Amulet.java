package dev.matswuuu.beeswarm.entity.amulet;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.xdark.clientapi.item.ItemStack;

public class Amulet extends AbstractArmorStandEntity<Amulet> {

    public Amulet(ItemStack texture) {
        this.width = 0.1f;
        this.height = 0.1f;
        this.texture = texture;
// todo:        onWorldChange((e, previousWorldName, currentWorldName) -> create());
    }

    @Override
    public void create() {
        super.create();
        entity.scale(0.3, 0.3, 0.3);
    }

}
