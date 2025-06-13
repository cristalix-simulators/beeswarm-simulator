package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.util.SkullUtil;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;
import gg.cristalix.enginex.Enginex;

@Component
public class BeeReader implements ByteBufReader<ClientBee> {

    @Override
    public Class<?> getType() {
        return ClientBee.class;
    }

    @Override
    public ClientBee read(ByteBufReadContext context, AdvancedByteBuf source) {
        val name = source.readString();
        val index = source.readInt();

        val player = Enginex.getPlayer();
        val playerV3 = new V3(player.getX(), player.getY(), player.getZ());
        return ClientBee.builder()
                .name(name)
                .index(index)
                .target(playerV3)
                .build();
    }

}
