package dev.matswuuu.beeswarm.packet.hive;

import dev.matswuuu.sprukkit.library.message.Message;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeConvertPollenPacket extends Message {

    int beeIndex;

    public BeeConvertPollenPacket(Player player, int beeIndex) {
        super(null, player);
        this.beeIndex = beeIndex;
    }

}
