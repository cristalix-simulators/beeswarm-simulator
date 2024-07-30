package dev.matswuuu.beeswarm.bytebuf.handlers.entity;

import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.field.FieldMob;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;
import ru.cristalix.enginex.Enginex;

public class FieldMobReader implements ByteBufReader<FieldMob> {

    @Override
    public Class<?> getType() {
        return FieldMob.class;
    }
    
    @Override
    public FieldMob read(ByteBufReadContext context, AdvancedByteBuf source) {
        val uuid = source.readUUID();
        val texture = source.readItem();
        val x = source.readInt();
        val y = source.readInt();
        val z = source.readInt();
        val maxHealth = source.readInt();
        val speed = source.readDouble();
        val width = source.readFloat();
        val height = source.readFloat();
        val scale = source.readDouble();
        return new FieldMob(uuid, maxHealth, new Location(x, y, z), speed,
                width, height, texture, scale);
    }
    
}
