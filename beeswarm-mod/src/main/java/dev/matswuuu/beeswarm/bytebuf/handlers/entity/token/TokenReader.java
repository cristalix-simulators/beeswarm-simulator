package dev.matswuuu.beeswarm.bytebuf.handlers.entity.token;

import dev.matswuuu.beeswarm.utils.Location;
import dev.matswuuu.beeswarm.entity.token.Token;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class TokenReader implements ByteBufReader<Token> {

    @Override
    public Class<?> getType() {
        return Token.class;
    }

    @Override
    public Token read(ByteBufReadContext context, AdvancedByteBuf source) {
        // todo: check all senders and change order of args
        val uuid = source.readUUID();
        val world = source.readString();
        val x = source.readDouble();
        val y = source.readDouble();
        val z = source.readDouble();
        val location = new Location(world, x, y, z);
        val texture = source.readItem();

        return Token.builder()
                .uuid(uuid)
                .width(1.5F)
                .height(1.5F)
                .texture(texture)
                .location(location)
                .originalLocation(location.clone().add(0.2, 0, 0.2))
                .build();
    }

}
