package dev.matswuuu.beeswarm.bytebuf.handlers.entity.enemy;

import dev.matswuuu.beeswarm.entity.mob.enemy.element.RespawnText;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class RespawnTextReader implements ByteBufReader<RespawnText> {

    @Override
    public Class<?> getType() {
        return RespawnText.class;
    }

    @Override
    public RespawnText read(ByteBufReadContext context, AdvancedByteBuf source) {
        val respawnText = new RespawnText(source.readString(), source.readString(), source.readInt());
        respawnText.setTimeCreated(source.readLong());
        respawnText.setPos(source.readV3());
        return respawnText;
    }

}
