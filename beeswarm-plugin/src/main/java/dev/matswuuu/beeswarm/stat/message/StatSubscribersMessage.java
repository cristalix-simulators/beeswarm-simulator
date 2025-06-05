package dev.matswuuu.beeswarm.stat.message;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatSubscribersMessage extends Message {

    Set<String> stats;

    public StatSubscribersMessage(Player player, Set<String> stats) {
        super(null, player);
        this.stats = stats;
    }

}
