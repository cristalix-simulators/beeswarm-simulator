package dev.matswuuu.beeswarm.message.stat;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import org.bukkit.entity.Player;

public class GetStatsPacket extends Message {

    public GetStatsPacket(AdvancedByteBuf byteBuf, Player player) {
        super(byteBuf, player);
    }

}
