package org.matswuuu.entity.amulet;

import dev.xdark.clientapi.item.ItemStack;
import lombok.val;
import lombok.var;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.UUID;

public final class Amulet extends AbstractEntity {
    public Amulet(ItemStack texture) {
        super(UUID.randomUUID(),null, 0, texture,0.1f, 0.1f);

        onWorldChanges((e, previousWorldName, currentWorldName) -> createEntity());
    }
}
