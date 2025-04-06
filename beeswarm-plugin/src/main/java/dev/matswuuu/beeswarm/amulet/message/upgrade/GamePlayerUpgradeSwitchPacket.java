package dev.matswuuu.beeswarm.amulet.message.upgrade;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerUpgradeSwitchPacket extends Message {

    @NotBlank
    String amuletType;

    public GamePlayerUpgradeSwitchPacket(AdvancedByteBuf byteBuf, Player player,
                                         String amuletType) {
        super(byteBuf, player);
        this.amuletType = amuletType;
    }

}
