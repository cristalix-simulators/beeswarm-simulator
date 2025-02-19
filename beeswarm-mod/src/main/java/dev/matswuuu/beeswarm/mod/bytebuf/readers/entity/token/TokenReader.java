package dev.matswuuu.beeswarm.mod.bytebuf.readers.entity.token;

import dev.matswuuu.beeswarm.mod.data.token.Token;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

@Component
public class TokenReader implements ByteBufReader<Token> {

    @Override
    public Class<?> getType() {
        return Token.class;
    }

    @Override
    public Token read(ByteBufReadContext context, AdvancedByteBuf source) {
        val name = source.readString();
        val uuid = source.readUUID();
        val pos = source.readV3();
        val lifetime = source.readLong();
        val availablePlayers = source.readUUIDSet();

        val token = new Token(name, uuid, lifetime);
        token.setPos(pos);
        token.setAvailablePlayers(availablePlayers);
        return token;
    }

}
