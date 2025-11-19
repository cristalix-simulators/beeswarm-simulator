package dev.matswuuu.beeswarm.passive.listener;

import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.field.flower.state.FlowerIceStateService;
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
public class PlayerMoveFrostWalkEventListener
        implements BukkitEventListener<PlayerMoveEvent> {

    FlowerIceStateService iceStateService;

    @Override
    public void onEvent(PlayerMoveEvent event) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        if (gamePlayer == null) return; // If player just joined
        if (!gamePlayer.hasPassiveAbility(PassiveAbility.FROST_WALK)) return;

        var block = gamePlayer.getCurrentBlock();
        if (block != null) {
            iceStateService.freeze(block, 1_500);
        }
    }

}
