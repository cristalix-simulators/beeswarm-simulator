package dev.matswuuu.beeswarm.packet.hive.slot.item;

import dev.matswuuu.sprukkit.library.message.Message;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerHiveSlotItemUsePaket extends Message {

    int beeIndex;
    String itemName;

    @Setter
    @NonFinal
    long amount;

    public GamePlayerHiveSlotItemUsePaket(AdvancedByteBuf byteBuf, Player player,
                                          int beeIndex, String itemName, long amount) {
        super(byteBuf, player);
        this.itemName = itemName;
        this.beeIndex = beeIndex;
        this.amount = amount;
    }

}
