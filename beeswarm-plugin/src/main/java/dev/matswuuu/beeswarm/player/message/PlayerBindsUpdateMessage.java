package dev.matswuuu.beeswarm.player.message;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerBindsUpdateMessage extends Message {

    Map<String, Integer> binds;

    public PlayerBindsUpdateMessage(Player player, Map<String, Integer> binds) {
        super(null, player);
        this.binds = binds;
    }

}
