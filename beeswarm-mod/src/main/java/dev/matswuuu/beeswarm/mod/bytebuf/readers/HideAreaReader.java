package dev.matswuuu.beeswarm.mod.bytebuf.readers;

import dev.matswuuu.beeswarm.mod.data.world.hidearea.HideArea;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.val;

@Component
public class HideAreaReader implements ByteBufReader<HideArea> {

    @Override
    public Class<?> getType() {
        return HideArea.class;
    }

    @Override
    public HideArea read(ByteBufReadContext context, AdvancedByteBuf source) {
        val worldName = source.readString();
        val bb = AxisAlignedBB.of(
                source.readDouble(), source.readDouble(), source.readDouble(),
                source.readDouble(), source.readDouble(), source.readDouble()
        );
        return new HideArea(worldName, bb);
    }

}
