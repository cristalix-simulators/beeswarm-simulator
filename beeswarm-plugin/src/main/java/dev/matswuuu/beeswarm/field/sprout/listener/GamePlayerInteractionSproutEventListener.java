package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.field.sprout.SproutService;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInteractionSproutEventListener {

    SproutService sproutService;
    RewardService rewardService;

    @GenericEventHandler
    public void onEvent(PlayerInteractEvent event) {
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK) return;

        var clickedBlock = event.getClickedBlock();
        sproutService.getSprouts().stream()
                .filter(v -> v.getConstruction().getBlocks().contains(clickedBlock))
                .findFirst()
                .ifPresent(sprout -> {
                    var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
                    rewardService.openPossibleRewardMenu(gamePlayer, sprout.getReward());
                });
    }

}
