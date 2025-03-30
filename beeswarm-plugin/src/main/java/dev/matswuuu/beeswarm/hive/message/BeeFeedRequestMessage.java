package dev.matswuuu.beeswarm.hive.message;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeFeedRequestMessage extends Message {

    int beeIndex;
    String itemName;

    public BeeFeedRequestMessage(Player player, int beeIndex, String itemName) {
        super(null, player);
        this.beeIndex = beeIndex;
        this.itemName = itemName;
    }

}
