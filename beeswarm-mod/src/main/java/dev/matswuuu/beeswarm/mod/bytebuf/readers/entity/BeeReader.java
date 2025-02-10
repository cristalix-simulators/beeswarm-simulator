package dev.matswuuu.beeswarm.mod.bytebuf.readers.entity;

import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@Component
public class BeeReader implements ByteBufReader<ClientBee> {

    @Override
    public Class<?> getType() {
        return ClientBee.class;
    }

    @Override
    public ClientBee read(ByteBufReadContext context, AdvancedByteBuf source) {
        val player = Enginex.getPlayer();
        val playerV3 = new V3(player.getX(), player.getY(), player.getZ());
        return ClientBee.builder()
                .index(source.readInt())
                .width(2)
                .height(2)
                .texture(source.readItem())
                .target(playerV3)
                .build();
    }

}
