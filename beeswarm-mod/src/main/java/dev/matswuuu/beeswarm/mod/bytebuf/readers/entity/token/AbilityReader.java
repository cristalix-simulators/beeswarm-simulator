package dev.matswuuu.beeswarm.mod.bytebuf.readers.entity.token;

import dev.matswuuu.beeswarm.mod.data.token.Ability;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

@Component
public class AbilityReader implements ByteBufReader<Ability> {

    @Override
    public Class<?> getType() {
        return Ability.class;
    }

    @Override
    public Ability read(ByteBufReadContext context, AdvancedByteBuf source) {
        val beeIndex = source.readInt();
        val name = source.readString();
        val uuid = source.readUUID();
        val pos = source.readV3();
        val lifetime = source.readLong();
        val availablePlayers = source.readUUIDSet();

        val token = new Ability(name, uuid, lifetime, beeIndex);
        token.setPos(pos);
        token.setAvailablePlayers(availablePlayers);
        return token;
    }

}
