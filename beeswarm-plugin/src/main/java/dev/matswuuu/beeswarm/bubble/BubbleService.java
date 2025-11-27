package dev.matswuuu.beeswarm.bubble;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.bubble.configuration.BubbleConfiguration;
import dev.matswuuu.beeswarm.bubble.payload.SpawnBubblesPayload;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.user.Calculation;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.PollenSource;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.PatchUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class BubbleService {

    Set<Bubble> bubbles = ConcurrentHashMap.newKeySet();
    FieldService fieldService;
    PollenManager pollenManager;
    MessageService messageService;
    BubbleConfiguration bubbleConfiguration;

    @Setter
    @NonFinal
    double spawnProbabilityMultiplier = 1;

    private boolean popBubble(User gamePlayer, Bubble bubble) {
        var playerLocation = gamePlayer.getPlayer().getLocation();
        var bubbleLocation = bubble.location();
        if (!playerLocation.getWorld().equals(bubbleLocation.getWorld())) return true;
        if (playerLocation.distanceSquared(bubbleLocation) > 2) return false;

        var patches = bubbleConfiguration.getPatchesCollect();
        var blocks = PatchUtil.getSurroundingPatches(patches, bubbleLocation.getBlock());

        for (var block : blocks) {
            var flowerBlock = fieldService.getFlowerBlock(block);
            if (flowerBlock == null || !fieldService.isFlower(block)) continue;

            var pollen = bubbleConfiguration.getPollenPerColor().get(flowerBlock.getColor());
            var calculation = new Calculation();
            calculation.setFunction(_ -> CalculationUtil.calculate(
                    gamePlayer,
                    Map.of(),
                    List.of(StatName.BUBBLE_POLLEN),
                    List.of(bubble.multiplier(), gamePlayer.hasPerk(Perk.DOUBLE_POLLEN) ? 2D : 1D),
                    pollen
            ));
            calculation.setInstantStats(StatName.INSTANT_BUBBLE_CONVERSION);
            pollenManager.collectPollen(
                    gamePlayer,
                    flowerBlock,
                    PollenSource.PASSIVE_ABILITY,
                    calculation
            );
        }

        return true;
    }

    @BukkitSync
    @Scheduled(fixedRate = 500, timeUnit = TimeUnit.MILLISECONDS)
    public void tick() {
        var currentTime = System.currentTimeMillis();
        bubbles.removeIf(bubble -> {
            var gamePlayer = GamePlayerUtil.getGamePlayer(bubble.playerId());
            if (gamePlayer == null) return true;
            return currentTime > bubble.removeTime() || popBubble(gamePlayer, bubble);
        });
    }

    private void sendData(User gamePlayer, Collection<Bubble> bubbles) {
        var data = new HashSet<SpawnBubblesPayload.BubbleData>();
        for (var bubble : bubbles) {
            var location = bubble.location();
            var pos = new double[]{location.getX(), location.getY(), location.getZ()};
            data.add(new SpawnBubblesPayload.BubbleData(pos, bubble.removeTime()));
        }

        var payload = new SpawnBubblesPayload(data);
        messageService.send(gamePlayer, MessageChannel.BUBBLE_SPAWN, payload);
    }

    public void spawnBubble(User gamePlayer, Bee bee, Location location) {
        var multiplier = bee.getLevel() * bubbleConfiguration.getBeeLevelMultiplier();
            if (bee.isGifted()) multiplier += bubbleConfiguration.getGiftedBlueBeeMultiplier();

        var removeTime = System.currentTimeMillis() + bubbleConfiguration.getLifetime().toMillis();

        var bubble = new Bubble(gamePlayer.getId(), location, multiplier, removeTime);
        bubbles.add(bubble);
        sendData(gamePlayer, Set.of(bubble));
    }

    public double getGatherSpawnProbability() {
        return bubbleConfiguration.getGatherSpawnProbability() * spawnProbabilityMultiplier;
    }

}
