package dev.matswuuu.beeswarm.bytebuf.handlers.entity;

import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.hive.bee.ability.Ability;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class AbilityReader implements ByteBufReader<Ability> {

    @Override
    public Class<?> getType() {
        return Ability.class;
    }

    @Override
    public Ability read(ByteBufReadContext context, AdvancedByteBuf source) {
        val tokenUuid = source.readUUID();
        val world = source.readString();
        val texture = source.readItem();
        val beeIndex = source.readInt();
        val x = source.readDouble();
        val y = source.readDouble();
        val z = source.readDouble();
        return new Ability(tokenUuid, beeIndex, new Location(world, x, y + 0.7, z), texture);
    }

}
