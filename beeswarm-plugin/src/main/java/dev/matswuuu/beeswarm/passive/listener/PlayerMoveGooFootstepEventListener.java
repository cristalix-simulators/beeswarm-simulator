package dev.matswuuu.beeswarm.passive.listener;

import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import dev.matswuuu.beeswarm.field.flower.state.GooService;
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
public class PlayerMoveGooFootstepEventListener
        implements BukkitEventListener<PlayerMoveEvent> {

    GooService gooService;

    @Override
    public void onEvent(PlayerMoveEvent event) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        if (gamePlayer == null) return; // If player just joined
        if (!gamePlayer.hasPassiveAbility(PassiveAbility.GOO_FOOTSTEP)) return;

        var block = gamePlayer.getCurrentBlock();
        if (block != null && !block.containsState(FlowerStateKey.GOO)) {
            gooService.setGoo(2_500, block);
        }
    }

}
