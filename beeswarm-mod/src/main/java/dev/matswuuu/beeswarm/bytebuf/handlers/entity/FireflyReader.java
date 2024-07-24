package dev.matswuuu.beeswarm.bytebuf.handlers.entity;

import dev.matswuuu.beeswarm.entity.mob.publicmob.firefly.Firefly;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

public class FireflyReader implements ByteBufReader<Firefly> {

    @Override
    public Class<?> getType() {
        return Firefly.class;
    }

    @Override
    public Firefly read(ByteBufReadContext context, AdvancedByteBuf source) {
        return null;
    }

}
