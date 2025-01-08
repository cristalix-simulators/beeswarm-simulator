package dev.matswuuu.beeswarm.listener.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.hive.PollenConversionService;
import dev.matswuuu.beeswarm.packet.hive.BeeConvertPollenPacket;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.message.listener.MessageListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeConvertPollenMessageListener implements MessageListener<BeeConvertPollenPacket> {

    PollenConversionService pollenConversionService;

    @Override
    public String getChannel() {
        return ModTransferChannel.HIVE_BEE_CONVERTED_HONEY;
    }

    @Override
    public void onPacketReceived(BeeConvertPollenPacket message) {
        User user = message.getGamePlayer();
        var beeIndex = message.getBeeIndex();
        var playerId = user.getId();
        var bee = user.getBees().get(beeIndex);

        var map = pollenConversionService.getBeesCooldown(playerId);
        var next = map.getOrDefault(beeIndex, 0L);
        var current = System.currentTimeMillis();

        if (next < current) {
            pollenConversionService.convert(user, bee);
            pollenConversionService.addBeeCooldown(playerId, beeIndex, current + 4_000);
        }
    }

}
