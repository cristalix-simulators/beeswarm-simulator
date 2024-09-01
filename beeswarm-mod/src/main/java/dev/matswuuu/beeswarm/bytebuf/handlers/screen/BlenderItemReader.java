package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.screen.blender.BlenderItem;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

public class BlenderItemReader implements ByteBufReader<BlenderItem> {

    @Override
    public Class<?> getType() {
        return BlenderItem.class;
    }

    @Override
    public BlenderItem read(ByteBufReadContext context, AdvancedByteBuf source) {
        return new BlenderItem(
                source.readString(),
                source.readStringList(),
                source.readMap(String.class, int.class)
        );
    }

}
