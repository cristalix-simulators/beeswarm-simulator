package dev.matswuuu.beeswarm.mod.bytebuf.readers.stat;

import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

@Component
public class StatReader implements ByteBufReader<Stat> {

    @Override
    public Class<?> getType() {
        return Stat.class;
    }

    @Override
    public Stat read(ByteBufReadContext context, AdvancedByteBuf object) {
        val name = object.readString();
        val value = object.readFloat();
        val defaultValue = object.readFloat();
        val countable = object.readBoolean();
        return new Stat(name, value, defaultValue, countable);
    }

}
