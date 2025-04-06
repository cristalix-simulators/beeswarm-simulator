package dev.matswuuu.beeswarm.amulet.message;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerRestoreAmuletPacket extends Message {

    @Min(0)
    int amuletIndex;

    public GamePlayerRestoreAmuletPacket(AdvancedByteBuf byteBuf, Player player,
                                         int amuletIndex) {
        super(byteBuf, player);
        this.amuletIndex = amuletIndex;
    }

}
