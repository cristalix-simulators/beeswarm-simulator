package dev.matswuuu.beeswarm.packet.bee.ability;

import dev.matswuuu.sprukkit.library.message.Packet;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeTokenAvailableCollectionPacket extends Packet {

    UUID tokenId;

    public BeeTokenAvailableCollectionPacket(Player player, UUID tokenId) {
        super(null, player);
        this.tokenId = tokenId;
    }

}
