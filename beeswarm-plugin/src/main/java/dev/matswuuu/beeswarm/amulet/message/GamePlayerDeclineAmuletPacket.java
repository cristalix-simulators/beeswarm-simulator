package dev.matswuuu.beeswarm.amulet.message;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import org.bukkit.entity.Player;

public class GamePlayerDeclineAmuletPacket extends Message {

    public GamePlayerDeclineAmuletPacket(AdvancedByteBuf byteBuf, Player player) {
        super(byteBuf, player);
    }

}
