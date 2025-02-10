package dev.matswuuu.beeswarm.mod.bytebuf.readers.field;

import dev.matswuuu.beeswarm.mod.data.field.Field;
import dev.matswuuu.beeswarm.mod.utils.BlockUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

@Component
public class FieldReader implements ByteBufReader<Field> {

    @Override
    public Class<?> getType() {
        return Field.class;
    }

    @Override
    public Field read(ByteBufReadContext context, AdvancedByteBuf source) {
        val name = source.readString();
        val world = source.readString();
        val area = BlockUtils.getCylVolume(source.readV3(), source.readInt(), 1);
        return new Field(name, world, area);
    }

}
