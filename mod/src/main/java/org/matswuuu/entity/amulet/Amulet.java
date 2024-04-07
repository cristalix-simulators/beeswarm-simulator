package org.matswuuu.entity.amulet;

import dev.xdark.clientapi.item.ItemStack;
import org.matswuuu.entity.AbstractEntity;

public final class Amulet extends AbstractEntity {
    public Amulet(ItemStack texture) {
        super(null,0, texture,0.1f, 0.1f);
    }
}
