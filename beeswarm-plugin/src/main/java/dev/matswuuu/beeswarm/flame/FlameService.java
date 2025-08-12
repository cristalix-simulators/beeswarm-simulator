package dev.matswuuu.beeswarm.flame;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.StatName;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.flame.configuration.FlameConfiguration;
import dev.matswuuu.beeswarm.flame.payload.SpawnFlamesPayload;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.PatchUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FlameService {

    Set<Flame> flames = new HashSet<>();
    FieldService fieldService;
    PollenManager pollenManager;
    MessageService messageService;
    FlameConfiguration flameConfiguration;

    private void collectPollen(User gamePlayer, Flame flame) {
        var patches = flameConfiguration.getPatchesCollect();
        var location = flame.location().getBlock();
        var blocks = PatchUtil.getSurroundingPatches(patches, location);

        for (var block : blocks) {
            var flowerBlock = fieldService.getFlowerBlock(block);
            if (flowerBlock == null || !fieldService.isFlower(block)) continue;

            var pollen = flameConfiguration.getPollenPerColor().get(flowerBlock.getColor());
            var collected = CalculationUtil.calculate(
                    gamePlayer,
                    Map.of(),
                    Set.of(StatName.FLAME_POLLEN),
                    Set.of(flame.multiplier()),
                    pollen
            );
            pollenManager.collectPollen(gamePlayer, flowerBlock, collected, List.of(StatName.INSTANT_FLAME_CONVERSION));
        }
    }

    private void giveHeatEffect(User gamePlayer, Flame flame) {
        var playerLocation = gamePlayer.getPlayer().getLocation();
        var flameLocation = flame.location();
        if (!playerLocation.getWorld().equals(flameLocation.getWorld()) ||
                playerLocation.distanceSquared(flameLocation) > 2) return;

        var flameHeatProperties = flameConfiguration.getFlameHeat();
        var effect = StackableEffectContainer.builder()
                .effectId("flame-heat")
                .texture(flameHeatProperties.getTexture())
                .localizedName(flameHeatProperties.getLocalizedName())
                .buffs(flameHeatProperties.getBuffs())
                .duration(flameHeatProperties.getDuration().toSeconds())
                .isRestoringDuration(false)
                .shouldBeSaved(false)
                .maxAmount(flameHeatProperties.getMaxAmount())
                .build();
        effect.resetTime();
        new EffectStartEvent<>(gamePlayer, effect).callEvent();
    }

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void tick() {
        var currentTime = System.currentTimeMillis();
        flames.removeIf(flame -> {
            var gamePlayer = GamePlayerUtil.getGamePlayer(flame.playerId());
            if (gamePlayer == null) return true;
            collectPollen(gamePlayer, flame);
            giveHeatEffect(gamePlayer, flame);
            return currentTime > flame.removeTime();
        });
    }

    private void sendData(User gamePlayer, Collection<Flame> flames) {
        var data = new HashSet<SpawnFlamesPayload.FlameData>();
        for (var flame : flames) {
            var location = flame.location();
            var pos = new double[]{location.getX(), location.getY(), location.getZ()};
            data.add(new SpawnFlamesPayload.FlameData(pos, flame.removeTime()));
        }

        var payload = new SpawnFlamesPayload(data);
        messageService.send(gamePlayer, MessageChannel.FLAME_SPAWN, payload);
    }

    public void spawnFlame(User gamePlayer, Bee bee, Location location) {
        var multiplier = bee.getLevel() * flameConfiguration.getBeeLevelMultiplier();
        var removeTime = System.currentTimeMillis() + flameConfiguration.getLifetime().toMillis();

        var flame = new Flame(gamePlayer.getId(), location, multiplier, removeTime);
        flames.add(flame);
        sendData(gamePlayer, Set.of(flame));
    }

    public void spawnFlame(User gamePlayer, Location location) {
        var multiplier = 0D;
        for (var bee : gamePlayer.getBees().getNotNullBees()) {
            if (bee.getBeeType().getColor() != Bee.Color.RED) continue;
            multiplier += bee.isGifted() ?
                    flameConfiguration.getGiftedRedBeeMultiplier() :
                    flameConfiguration.getRedBeeMultiplier();
        }
        var removeTime = System.currentTimeMillis() + flameConfiguration.getLifetime().toMillis();

        var flame = new Flame(gamePlayer.getId(), location, multiplier, removeTime);
        flames.add(flame);
        sendData(gamePlayer, Set.of(flame));
    }

    public double getGatherSpawnProbability() {
        return flameConfiguration.getGatherSpawnProbability();
    }

}
