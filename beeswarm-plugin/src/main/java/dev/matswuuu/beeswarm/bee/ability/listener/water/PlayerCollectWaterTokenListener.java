package dev.matswuuu.beeswarm.bee.ability.listener.water;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.state.FlowerWaterStateService;
import dev.matswuuu.beeswarm.hive.bee.ability.tokenlink.TokenLink;
import dev.matswuuu.beeswarm.hive.bee.ability.water.WaterAbility;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.BlockUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerCollectWaterTokenListener {

    FieldService fieldService;
    FlowerWaterStateService waterStateService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<WaterAbility> event) {
        var gamePlayer = event.getGamePlayer();
        var field = gamePlayer.getCurrentField();
        if (field == null) return;

        var mid = event.getFlowerBlock().getLocation();
        var token = event.getToken();
        var radius = token.getRadius();
        var duration = token.getDuration();

        var blocks = BlockUtils.getVolume(mid, radius);
        for (var location : blocks) {
            var flowerBlock = fieldService.getFlowerBlock(location);
            if (flowerBlock == null) continue;

            waterStateService.water(flowerBlock, (long) duration);
        }
    }

}
