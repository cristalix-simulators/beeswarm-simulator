package dev.matswuuu.beeswarm.bytebuf.handlers.slot;

import dev.matswuuu.beeswarm.utils.Location;
import dev.matswuuu.beeswarm.hive.slot.HiveSlot;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class HiveSlotReader implements ByteBufReader<HiveSlot> {

    @Override
    public Class<?> getType() {
        return HiveSlot.class;
    }

    @Override
    public HiveSlot read(ByteBufReadContext context, AdvancedByteBuf source) {
        val worldName = source.readString();
        val x = source.readDouble() + 0.5;
        val y = source.readDouble() - 0.7;
        val z = source.readDouble() + 0.5;
        val yaw = source.readFloat();
        val location = new Location(worldName, x, y, z, yaw, 0);
        val texture = source.readItem();

        return HiveSlot.builder()
                .location(location)
                .texture(texture)
                .build();
    }

}
