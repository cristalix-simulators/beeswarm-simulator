package dev.matswuuu.beeswarm.passive.listener;

import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.PollenSource;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerMoveEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerMoveGatheringWalkEventListener
        implements BukkitEventListener<PlayerMoveEvent> {

    PollenManager pollenManager;

    @Override
    public void onEvent(PlayerMoveEvent event) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        if (gamePlayer == null) return; // If player just joined
        if (!gamePlayer.hasPassiveAbility(PassiveAbility.GATHERING_WALK)) return;

        var block = gamePlayer.getCurrentBlock();
        if (block != null) {
            pollenManager.collectPollen(gamePlayer, block, PollenSource.PASSIVE_ABILITY, block.getValue() + 1);
        }
    }

}
