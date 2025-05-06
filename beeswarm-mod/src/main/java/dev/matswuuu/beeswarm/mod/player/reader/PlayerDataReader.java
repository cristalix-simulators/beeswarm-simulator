package dev.matswuuu.beeswarm.mod.player.reader;

import dev.matswuuu.beeswarm.mod.player.data.BeeSwarmGamePlayer;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

@Component
public class PlayerDataReader implements ByteBufReader<BeeSwarmGamePlayer> {

    @Override
    public Class<?> getType() {
        return BeeSwarmGamePlayer.class;
    }

    @Override
    public BeeSwarmGamePlayer read(ByteBufReadContext context, AdvancedByteBuf source) {
        val playerId = source.readUUID();
        val vipUntil = source.readLong();

        val playerData = new BeeSwarmGamePlayer(playerId);
        playerData.setVipUntil(vipUntil);
        return playerData;
    }

}
