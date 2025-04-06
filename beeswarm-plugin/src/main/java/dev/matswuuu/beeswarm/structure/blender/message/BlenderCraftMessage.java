package dev.matswuuu.beeswarm.structure.blender.message;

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
public class BlenderCraftMessage extends Message {

    @NotBlank
    String structureName;
    @NotBlank
    String itemName;
    @Min(1)
    long amount;

    public BlenderCraftMessage(Player player,
                               String structureName,
                               String itemName,
                               long amount) {
        super(null, player);
        this.structureName = structureName;
        this.itemName = itemName;
        this.amount = amount;
    }

}
