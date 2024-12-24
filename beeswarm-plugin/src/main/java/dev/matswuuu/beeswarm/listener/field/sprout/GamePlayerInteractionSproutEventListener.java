package dev.matswuuu.beeswarm.listener.field.sprout;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.field.sprout.SproutManager;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MCUtil;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInteractionSproutEventListener {

    SproutManager sproutManager;

    @Async
    @GenericEventHandler
    public void onEvent(PlayerInteractEvent event) {
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK) return;

        var clickedBlock = event.getClickedBlock();
        var sprouts = sproutManager.getSprouts();
        sprouts.stream()
                .filter(v -> v.getConstruction().getBlocks().contains(clickedBlock))
                .findFirst()
                .ifPresent(sprout -> {
                    ModTransferManager.get().send(ModTransferChannel.SPROUT_REWARDS_PREVIEW, event.getPlayer(),
                        field
                    );
                });
    }

}
