package dev.matswuuu.beeswarm.bytebuf.handlers.entity;

import dev.matswuuu.beeswarm.utils.EntityUtil;
import dev.matswuuu.beeswarm.utils.Location;
import dev.matswuuu.beeswarm.hive.bee.Bee;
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
                .speed(0.02)
                .width(2)
                .height(2)
                .texture(source.readItem())
                .location(new Location(EntityUtil.getPlayerV3()))
                .build();
    }

}
