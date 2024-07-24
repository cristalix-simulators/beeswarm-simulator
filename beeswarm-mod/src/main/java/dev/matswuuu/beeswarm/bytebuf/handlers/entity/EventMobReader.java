package dev.matswuuu.beeswarm.bytebuf.handlers.entity;

import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMob;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class EventMobReader implements ByteBufReader<EventMob> {

    @Override
    public Class<?> getType() {
        return EventMob.class;
    }
    
    @Override
    public EventMob read(ByteBufReadContext context, AdvancedByteBuf source) {
        val uuid = source.readUUID();
        val texture = source.readItem();
        val maxHealth = source.readInt();
        val speed = source.readDouble();
        val width = source.readFloat();
        val height = source.readFloat();
        val x = source.readInt();
        val y = source.readInt();
        val z = source.readInt();
        val gifted = source.readBoolean();

        return new EventMob(uuid, maxHealth, new Location(x, y, z), speed,
                width, height, texture, gifted);
    }
    
}
