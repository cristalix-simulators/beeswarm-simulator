package dev.matswuuu.beeswarm.packet.amulet.upgrade;

import dev.matswuuu.sprukkit.library.message.Message;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GamePlayerUpgradeAmuletPacket extends Message {

    String amuletType;

    public GamePlayerUpgradeAmuletPacket(AdvancedByteBuf byteBuf, Player player,
                                         String amuletType) {
        super(byteBuf, player);
        this.amuletType = amuletType;
    }

}
