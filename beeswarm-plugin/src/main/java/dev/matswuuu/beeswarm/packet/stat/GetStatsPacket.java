package dev.matswuuu.beeswarm.packet.stat;

import dev.matswuuu.sprukkit.library.message.Message;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import org.bukkit.entity.Player;

public class GetStatsPacket extends Message {

    public GetStatsPacket(AdvancedByteBuf byteBuf, Player player) {
        super(byteBuf, player);
    }

}
