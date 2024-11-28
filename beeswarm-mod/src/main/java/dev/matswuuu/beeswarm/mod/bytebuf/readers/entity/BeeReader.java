package dev.matswuuu.beeswarm.mod.bytebuf.readers.entity;

import dev.matswuuu.beeswarm.mod.data.entity.bee.Bee;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

public class BeeReader implements ByteBufReader<Bee> {

    @Override
    public Class<?> getType() {
        return Bee.class;
    }

    @Override
    public Bee read(ByteBufReadContext context, AdvancedByteBuf source) {
        return Bee.builder()
                .index(source.readInt())
                .speed(0.032)
                .width(2)
                .height(2)
                .texture(source.readItem())
                .build();
    }

}
