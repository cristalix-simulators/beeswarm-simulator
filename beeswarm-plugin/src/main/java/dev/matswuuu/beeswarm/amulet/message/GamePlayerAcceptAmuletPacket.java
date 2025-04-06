package dev.matswuuu.beeswarm.amulet.message;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import org.bukkit.entity.Player;

public class GamePlayerAcceptAmuletPacket extends Message {

    public GamePlayerAcceptAmuletPacket(AdvancedByteBuf byteBuf, Player player) {
        super(byteBuf, player);
    }

}
