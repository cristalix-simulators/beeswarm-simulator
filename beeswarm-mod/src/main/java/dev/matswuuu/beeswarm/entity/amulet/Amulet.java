package dev.matswuuu.beeswarm.entity.amulet;

import dev.xdark.clientapi.item.ItemStack;
import dev.matswuuu.sprukkit.entity.AbstractEntity;

import java.util.UUID;

public final class Amulet extends AbstractEntity {

    public Amulet(ItemStack texture) {
        super(UUID.randomUUID(), null, 0, texture, 0.1f, 0.1f);

        onWorldChange((e, previousWorldName, currentWorldName) -> createEntity());
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.scale(0.3, 0.3, 0.3);
    }

}
