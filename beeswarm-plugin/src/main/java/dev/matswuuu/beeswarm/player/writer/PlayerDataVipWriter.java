package dev.matswuuu.beeswarm.player.writer;

import dev.matswuuu.beeswarm.PlayerData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import org.springframework.stereotype.Component;

@Component
public class PlayerDataVipWriter implements PlayerDataWriter {

    @Override
    public byte getId() {
        return PlayerData.VIP;
    }

    @Override
    public void write(User gamePlayer, AdvancedByteBuf buffer) {
        buffer.writeLong(gamePlayer.getVipUntil());
    }

}
