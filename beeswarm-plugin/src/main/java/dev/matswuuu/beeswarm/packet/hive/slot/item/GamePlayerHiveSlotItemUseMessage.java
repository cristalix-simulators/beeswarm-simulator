package dev.matswuuu.beeswarm.packet.hive.slot.item;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerHiveSlotItemUseMessage extends Message {

    @Min(0)
    int beeIndex;
    @NotBlank
    String itemName;
    @Min(1)
    long amount;

    public GamePlayerHiveSlotItemUseMessage(AdvancedByteBuf byteBuf, Player player,
                                            int beeIndex, String itemName, long amount) {
        super(byteBuf, player);
        this.itemName = itemName;
        this.beeIndex = beeIndex;
        this.amount = amount;
    }

}
