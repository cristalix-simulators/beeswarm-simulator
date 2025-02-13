package dev.matswuuu.beeswarm.handler.bee;

import dev.matswuuu.beeswarm.controller.bee.handler.BeeAbilityHandler;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.hive.bee.ability.AbilityService;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.TimeRandomUtils;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.util.BlockUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServerBeeAbilityHandler extends BeeAbilityHandler {

    // todo: move to config
    private static int MIN = 25;
    private static int MAX = 75;
    private static int SPAWN_RADIUS = 6;

    CacheManager cacheManager;
    SchedulerService schedulerService;
    FieldService fieldService;
    AbilityService abilityService;

    public ServerBeeAbilityHandler(BeeEntityController beeEntityController,
                                   CacheManager cacheManager,
                                   SchedulerService schedulerService,
                                   FieldService fieldService,
                                   AbilityService abilityService) {
        super(beeEntityController);
        this.cacheManager = cacheManager;
        this.schedulerService = schedulerService;
        this.fieldService = fieldService;
        this.abilityService = abilityService;
    }

    private Data getData(String uniqueId, int beeIndex) {
        var id = "bee-token-%s".formatted(beeIndex);
        var cache = cacheManager.getCache(uniqueId);
        var data = cache.get(id, Data.class);

        if (data == null) {
            data = new Data();
            cache.put(id, data);
        }

        return data;
    }

    private void updateCooldown(Data data) {
        var cooldown = RandomUtils.nextInt(MIN, MAX);
        data.setNext(TimeUtil.millis() + cooldown * 1_000L);
    }

    private AbstractAbility.AbilityType getAbilityType(User user, List<Location> area) {
        AbstractAbility.AbilityType abilityType = null;

        var field = fieldService.getField(user);
        if (field == null && !user.getTargetMobs().isEmpty()) {
            area.removeIf(b -> {
                var type = b.getBlock().getType();
                return type.isSolid() || type.id >= 3_000;
            });
            abilityType = AbstractAbility.AbilityType.ATTACK;
        } else if (field != null) {
            area.removeIf(b -> fieldService.getFlowerBlock(b) == null);
            abilityType = user.getTargetMobs().isEmpty() ?
                    AbstractAbility.AbilityType.POLLEN :
                    AbstractAbility.AbilityType.ATTACK;
        }

        if (area.size() < Math.pow(SPAWN_RADIUS, 2) - SPAWN_RADIUS * 2) return null;
        else return abilityType;
    }

    @Override
    protected V3 getToken(UUID playerId, int beeIndex) {
        var data = getData(playerId.toString(), beeIndex);

        var target = data.getTarget();
        if (target != null) return target;

        if (data.getNext() > TimeUtil.millis()) return null;
        updateCooldown(data);

        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        var playerLocation = gamePlayer.getPlayer().getLocation();
        var area = BlockUtils.getVolume(
                playerLocation.clone().add(-SPAWN_RADIUS, 0, -SPAWN_RADIUS),
                playerLocation.clone().add(SPAWN_RADIUS, 0, SPAWN_RADIUS)
        );
        var abilityType = getAbilityType(gamePlayer, area);
        if (abilityType == null) return null;

        var bee = gamePlayer.getBees().get(beeIndex);
        var abilityName = abilityService.getAbility(bee, abilityType);
        if (abilityName == null) return null;
        data.setAbilityName(abilityName);

        var location = RandomUtil.getRandomElement(area);
        target = new V3(location.getX(), location.getY(), location.getZ());
        data.setTarget(target);
        return target;
    }

    @Override
    protected void spawnToken(UUID playerId, int beeIndex) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        var bee = gamePlayer.getBees().get(beeIndex);
        var data = getData(playerId.toString(), beeIndex);
        var abilityName = data.getAbilityName();
        var target = data.getTarget();
        schedulerService.runTask(() ->
                abilityService.createToken(gamePlayer, bee, abilityName, target)
        );
        data.setTarget(null);
    }

    @Setter
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class Data {

        long next = TimeUtil.millis();
        V3 target;
        String abilityName;

    }

}
