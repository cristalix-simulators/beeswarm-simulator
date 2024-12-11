package dev.matswuuu.beeswarm.packet.hive;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.message.hive.BeeConvertPollenMessagePacket;
import dev.matswuuu.beeswarm.hive.PollenConversionService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.PacketListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeConvertPollenPacketListener implements PacketListener<BeeConvertPollenMessagePacket> {

    PollenConversionService pollenConversionService;

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_BEE_CONVERTED_HONEY;
    }

    @Override
    public void onPacketReceived(BeeConvertPollenMessagePacket packet) {
        User user = packet.getGamePlayer();
        var beeIndex = packet.getBeeIndex();
        var playerId = user.getId();
        var bee = user.getBees().get(beeIndex);

        var map = pollenConversionService.getBeesCooldown(playerId);
        var next = map.getOrDefault(beeIndex, 0L);
        var current = System.currentTimeMillis();

        var hasSubscription = user.getSubscriptions().containsKey("honey_speed");
        if (hasSubscription) next =- 2_000L;

        if (next < current) {
            pollenConversionService.convert(user, bee);
            pollenConversionService.addBeeCooldown(playerId, beeIndex, current + 3_000);
        }
    }

}
