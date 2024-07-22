package dev.matswuuu.beeswarm.bytebuf.handlers.entity;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class BeeReader implements ByteBufReader<Bee> {

    @Override
    public Class<?> getType() {
        return Bee.class;
    }

    @Override
    public Bee read(ByteBufReadContext context, AdvancedByteBuf source) {
        val index = source.readInt();
        val texture = source.readItem();
        return new Bee(index, texture);
    }

}
