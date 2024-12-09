package dev.matswuuu.beeswarm.packet.donate;

import dev.matswuuu.sprukkit.library.message.Packet;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerDonateBuyPacket extends Packet {

    String keyName;
    int amount;

    public GamePlayerDonateBuyPacket(Player player, String keyName, int amount) {
        super(null, player);
        this.keyName = keyName;
        this.amount = amount;
    }

}
