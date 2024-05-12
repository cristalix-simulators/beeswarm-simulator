package org.matswuuu.entity.amulet;

import dev.xdark.clientapi.item.ItemStack;
import org.matswuuu.entity.AbstractEntity;

import java.util.UUID;

public final class Amulet extends AbstractEntity {

    public Amulet(ItemStack texture) {
        super(UUID.randomUUID(),null, 0, texture, 0.1f, 0.1f);

        onWorldChanges((e, previousWorldName, currentWorldName) -> createEntity());
    }

}
