package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen;

import dev.matswuuu.beeswarm.mod.screen.blender.BlenderItem;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

@Component
public class BlenderItemReader implements ByteBufReader<BlenderItem> {

    @Override
    public Class<?> getType() {
        return BlenderItem.class;
    }

    @Override
    public BlenderItem read(ByteBufReadContext context, AdvancedByteBuf source) {
        return new BlenderItem(
                source.readString(),
                source.readMap(String.class, long.class)
        );
    }

}
