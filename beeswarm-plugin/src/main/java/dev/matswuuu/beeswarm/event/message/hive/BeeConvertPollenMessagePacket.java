package dev.matswuuu.beeswarm.event.message.hive;

import dev.matswuuu.sprukkit.library.message.Packet;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeConvertPollenMessagePacket extends Packet {

    int beeIndex;

    public BeeConvertPollenMessagePacket(Player player, int beeIndex) {
        super(null, player);
        this.beeIndex = beeIndex;
    }

}
