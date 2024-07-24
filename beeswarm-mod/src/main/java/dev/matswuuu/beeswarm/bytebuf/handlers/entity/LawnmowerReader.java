package dev.matswuuu.beeswarm.bytebuf.handlers.entity;

import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge.Lawnmower;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

public class LawnmowerReader implements ByteBufReader<Lawnmower> {

    @Override
    public Class<?> getType() {
        return Lawnmower.class;
    }
    
    @Override
    public Lawnmower read(ByteBufReadContext context, AdvancedByteBuf source) {
        val texture = source.readItem();
        val speed = source.readDouble();
        val width = source.readFloat();
        val height = source.readFloat();
        val x1 = source.readInt();
        val y1 = source.readInt();
        val z1 = source.readInt();
        val x2 = source.readInt();
        val y2 = source.readInt();
        val z2 = source.readInt();
        return new Lawnmower(new Location(x1, y1, z1), speed, width, height,
                texture, new V3(x2, y2, z2));
    }
    
}
