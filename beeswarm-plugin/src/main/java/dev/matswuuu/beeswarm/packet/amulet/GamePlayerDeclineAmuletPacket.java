package dev.matswuuu.beeswarm.packet.amulet;

import dev.matswuuu.sprukkit.library.message.Message;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import org.bukkit.entity.Player;

public class GamePlayerDeclineAmuletPacket extends Message {

    public GamePlayerDeclineAmuletPacket(AdvancedByteBuf byteBuf, Player player) {
        super(byteBuf, player);
    }

}
