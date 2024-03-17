package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.token.BeeToken;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class BeeEntity extends AbstractEntity {
    final UUID uuid;

    ItemStack texture;

    long untilStop = 0;
    double animationStep = 0;

    boolean movingBack = false;
    boolean movingToPlayer = false;
    boolean gathering = false;

    V3 currentPollen;

    public BeeEntity(ModTransfer data) {
        super(0.015);
        this.uuid = data.readUUID();
        this.texture = data.readItem();

        BeeManager.getBees().add(this);
        // todo: replace with texture
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, ItemStack.of(Item.of(397), 1, 1));
    }
}
