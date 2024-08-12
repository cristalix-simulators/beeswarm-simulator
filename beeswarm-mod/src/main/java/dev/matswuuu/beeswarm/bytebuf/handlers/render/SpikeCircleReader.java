package dev.matswuuu.beeswarm.bytebuf.handlers.render;

import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.SpikeCircle;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

public class SpikeCircleReader implements ByteBufReader<SpikeCircle> {

    @Override
    public Class<?> getType() {
        return SpikeCircle.class;
    }

    @Override
    public SpikeCircle read(ByteBufReadContext context, AdvancedByteBuf source) {
        return new SpikeCircle(source.readV3());
    }

}
