package dev.matswuuu.beeswarm.player.writer;

import dev.matswuuu.beeswarm.PlayerData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import org.springframework.stereotype.Component;

@Component
public class PlayerDataPerksWriter implements PlayerDataWriter {

    @Override
    public byte getId() {
        return PlayerData.PERKS;
    }

    @Override
    public void write(User gamePlayer, AdvancedByteBuf buffer) {
        var perks = gamePlayer.getSubscriptions().keySet();
        buffer.writeStringCollection(perks);
    }

}
