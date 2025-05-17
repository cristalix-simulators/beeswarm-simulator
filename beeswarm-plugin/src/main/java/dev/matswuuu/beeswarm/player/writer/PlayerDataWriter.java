package dev.matswuuu.beeswarm.player.writer;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import org.bukkit.entity.Player;

public interface PlayerDataWriter {

    byte getId();

    void write(User gamePlayer, AdvancedByteBuf buffer);

}
