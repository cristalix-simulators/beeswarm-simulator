package dev.matswuuu.beeswarm.stat.message;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

import java.util.Set;

public class StatSubscribersMessage extends Message {

    public StatSubscribersMessage(AdvancedByteBuf byteBuf, Player player) {
        super(byteBuf, player);
    }

    public Set<String> getStats() {
        return byteBuf.readStringSet();
    }

}
