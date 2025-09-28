package dev.matswuuu.beeswarm.bee.handler;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeAttackHandler;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.event.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.entity.mob.event.EventMob;
import dev.matswuuu.beeswarm.event.user.mob.UserAttackEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServerBeeAttackHandler extends BeeAttackHandler {

    CooldownService cooldownService;

    public ServerBeeAttackHandler(BeeEntityController beeEntityController,
                                  CooldownService cooldownService) {
        super(beeEntityController);
        this.cooldownService = cooldownService;
    }

    private int countDamage(Bee bee, User user) {
        var additionalDamage = switch (bee.getBeeType().getColor()) {
            case COLORLESS -> StatName.BEE_COLORLESS_ATTACK;
            case BLUE -> StatName.BEE_BLUE_ATTACK;
            case RED -> StatName.BEE_RED_ATTACK;
        };

        var statMap = user.getStatMap();
        var total = (bee.getDamage() * statMap.getValue(additionalDamage) *
                statMap.getValue(StatName.BEE_ATTACK)) * (bee.isGifted() ? 1.5 : 1);
        return (int) total;
    }
    
    @Override
    protected SortedMap<V3, Integer> getTargetMobs(UUID playerId) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        if (gamePlayer == null) return Collections.emptySortedMap();

        var targetMobs = gamePlayer.getTargetMobs();
        var playerPosition = beeEntityController.getPlayerPosition(playerId);
        var comparator = Comparator.<V3>comparingDouble(o -> o.squaredDistance(playerPosition));

        var map = new TreeMap<V3, Integer>(comparator);
        for (int i = 0; i < targetMobs.size(); i++) {
            var location = targetMobs.get(i).getLocation();
            if (location != null) {
                var v3 = new V3(location.getX(), location.getY(), location.getZ());
                map.put(v3, i);
            }
        }

        return map;
    }

    @Override
    protected V3 getBeePosition(UUID playerId, int beeIndex, int targetIndex) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        var mobEntity = gamePlayer.getTargetMobs().get(targetIndex).getEntity();

        var yaw = mobEntity.getHeadRotation();
        if (yaw > 180) yaw -= 360;
        else if (yaw < -180) yaw += 360;
        var beesSize = gamePlayer.getBees().size();
        var yawBee = (yaw + 205 - (25 * beesSize) + 50 * beeIndex) % 360;

        var bb = mobEntity.getBoundingBox();
        var radius = Math.abs(bb.a - bb.d);
        var multiplier = Math.max(0.8, radius / 1.4);

        var radians = Math.toRadians(yawBee);
        var sideOffset = new V3(-Math.sin(radians), 0, Math.cos(radians))
                .multiply(multiplier + RandomUtils.nextDouble(0, 0.2));
        var currentX = mobEntity.getX() + sideOffset.getX();
        var currentY = bb.b + mobEntity.getHeadHeight();
        var currentZ = mobEntity.getZ() + sideOffset.getZ();
        return new V3(currentX, currentY, currentZ);
    }

    public EnemyMob getTarget(User gamePlayer) {
        var targetMobs = gamePlayer.getTargetMobs();
        var playerLocation = gamePlayer.getPlayer().getLocation();
        targetMobs.sort(Comparator.comparing(mob -> {
            var mobLocation = mob.getLocation();
            if (mobLocation.getWorld().equals(playerLocation.getWorld())) {
                return mobLocation.distanceSquared(playerLocation);
            } else {
                return Double.MAX_VALUE;
            }
        }));
        return targetMobs.isEmpty() ? null : targetMobs.getFirst();
    }

    @Override
    protected void attack(UUID playerId, int beeIndex) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);

        cooldownService.cacheExecute(gamePlayer, "attack-mob-%s".formatted(beeIndex), () -> {
            var target = getTarget(gamePlayer);

            var bee = gamePlayer.getBees().get(beeIndex);
            if (bee.getLevel() < target.getLevel()) {
                ModTransferManager.get().sendBulk(MessageChannel.MOB_DAMAGE,
                        gamePlayer, beeIndex, 0, false);
                return;
            }

            var totalDamage = countDamage(bee, gamePlayer);
            var beforeCrit = totalDamage;
            totalDamage = (int) CalculationUtil.crit(gamePlayer, totalDamage);
            var crit = beforeCrit != totalDamage;

            ModTransferManager.get().sendBulk(MessageChannel.MOB_DAMAGE,
                    gamePlayer, beeIndex, totalDamage, crit);

            var health = target.getHealth() - totalDamage;
            target.setHealth(health);
            new UserAttackEnemyMobEvent<>(gamePlayer, target, totalDamage).callEvent();

            if (target instanceof EventMob eventMob) {
                var dealtDamageMap = eventMob.getDealtDamageMap();
                dealtDamageMap.merge(gamePlayer.getId(), totalDamage, Integer::sum);
            }

            if (health <= 0) {
                if (target instanceof EventMob eventMob) {
                    new EventMobDefeatedEvent(eventMob).callEvent();
                } else {
                    new UserDefeatEnemyMobEvent<>(gamePlayer, target).callEvent();
                }

                target.setHealth(target.getMaxHealth());
                target.getEntity().die();
                gamePlayer.getTargetMobs().remove(target);
            }
        }, 2, TimeUnit.SECONDS);
    }

}
