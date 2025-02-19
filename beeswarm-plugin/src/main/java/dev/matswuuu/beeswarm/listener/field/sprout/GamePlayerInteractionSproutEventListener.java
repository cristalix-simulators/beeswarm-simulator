package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInteractionSproutEventListener {

    SproutService sproutService;

    @Async
    @GenericEventHandler
    public void onEvent(PlayerInteractEvent event) {
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK) return;

        var clickedBlock = event.getClickedBlock();
        sproutService.getSprouts().stream()
                .filter(v -> v.getConstruction().getBlocks().contains(clickedBlock))
                .findFirst()
                .ifPresent(sprout ->
                        ModTransferManager.get().sendLimited(
                                ModTransferChannel.SPROUT_REWARDS_PREVIEW_OPEN, event.getPlayer(), 3, TimeUnit.SECONDS,
                                sprout.getReward()
                        )
                );
    }

}
