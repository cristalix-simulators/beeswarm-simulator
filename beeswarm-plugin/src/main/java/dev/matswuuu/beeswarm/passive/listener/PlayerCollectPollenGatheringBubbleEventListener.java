package dev.matswuuu.beeswarm.passive.listener;

import dev.matswuuu.beeswarm.bubble.BubbleService;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.event.user.pollen.PlayerCollectPollenEvent;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerCollectPollenGatheringBubbleEventListener
        implements BukkitEventListener<PlayerCollectPollenEvent> {

    private static final double PROBABILITY = 0.02;

    BubbleService bubbleService;

    @Override
    public void onEvent(PlayerCollectPollenEvent event) {
        var gamePlayer = event.getGamePlayer();
        if (!gamePlayer.hasPassiveAbility(PassiveAbility.GATHERING_BUBBLE)) return;

        if (RandomUtils.nextDouble(0, 1) <= PROBABILITY) {
            var flowerBlock = event.getFlowerBlock();
            var bees = gamePlayer.getBees().getNotNullBees();
            if (bees.isEmpty()) return;
            var bee = RandomUtil.getRandomElement(bees);
            bubbleService.spawnBubble(gamePlayer, bee, flowerBlock.getLocation());
        }
    }

}
