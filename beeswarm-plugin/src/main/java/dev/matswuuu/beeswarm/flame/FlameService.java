package dev.matswuuu.beeswarm.flame;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.effect.EffectService;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.flame.configuration.FlameConfiguration;
import dev.matswuuu.beeswarm.flame.payload.SpawnFlamesPayload;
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
@RequiredArgsConstructor
public class FlameService {

    Set<Flame> flames = ConcurrentHashMap.newKeySet();
    FieldService fieldService;
    PollenManager pollenManager;
    MessageService messageService;
    EffectService effectService;
    FlameConfiguration flameConfiguration;

    @Setter
    @NonFinal
    double lifetimeMultiplier = 1;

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
            pollenManager.collectPollen(gamePlayer, flowerBlock, PollenSource.PASSIVE_ABILITY, collected, List.of(StatName.INSTANT_FLAME_CONVERSION));
        }
    }

    private void giveHeatEffect(User gamePlayer, Flame flame) {
        var playerLocation = gamePlayer.getPlayer().getLocation();
        var flameLocation = flame.location();
        if (!playerLocation.getWorld().equals(flameLocation.getWorld()) ||
                playerLocation.distanceSquared(flameLocation) > 2) return;

        var flameHeatProperties = flameConfiguration.getFlameHeat();
        var effect = new StackableEffectContainer()
                .setMaxAmount(flameHeatProperties.getMaxAmount())
                .setEffectId("flame-heat")
                .setTexture(flameHeatProperties.getTexture())
                .setLocalizedName(flameHeatProperties.getLocalizedName())
                .setBuffs(flameHeatProperties.getBuffs())
                .setDuration(flameHeatProperties.getDuration().toMillis())
                .setRestoringDuration(false)
                .setShouldBeSaved(false)
                .setTickable(true);
        effect.resetTime();
        effectService.startEffect(gamePlayer, effect);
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

    private long getRemoveTime() {
        var lifetime = (long) (flameConfiguration.getLifetime().toMillis() * lifetimeMultiplier);
        return System.currentTimeMillis() + lifetime;
    }

    public void spawnFlame(User gamePlayer, Bee bee, Location location) {
        var multiplier = bee.getLevel() * flameConfiguration.getBeeLevelMultiplier();
        var removeTime = getRemoveTime();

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
        var removeTime = getRemoveTime();

        var flame = new Flame(gamePlayer.getId(), location, multiplier, removeTime);
        flames.add(flame);
        sendData(gamePlayer, Set.of(flame));
    }

    public double getGatherSpawnProbability() {
        return flameConfiguration.getGatherSpawnProbability();
    }

}
