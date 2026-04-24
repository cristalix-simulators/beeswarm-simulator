package dev.matswuuu.beeswarm.bee.handler;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeAbilityHandler;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.ability.AbilityService;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.Vec3D;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServerBeeAbilityHandler extends BeeAbilityHandler {

    // todo: move to config
    private static final int MIN = 10;
    private static final int MAX = 45;
    private static final int SPAWN_RADIUS = 6;
    private static final int MIN_AREA_SIZE = SPAWN_RADIUS * SPAWN_RADIUS - SPAWN_RADIUS * 2;
    private static final long MOVING_AREA_REFRESH = 500;
    private static final long STATIONARY_AREA_REFRESH = 1_500;

    CacheManager cacheManager;
    FieldService fieldService;
    AbilityService abilityService;
    TokenService tokenService;

    public ServerBeeAbilityHandler(BeeEntityController beeEntityController,
                                   CacheManager cacheManager,
                                   FieldService fieldService,
                                   AbilityService abilityService,
                                   TokenService tokenService) {
        super(beeEntityController);
        this.cacheManager = cacheManager;
        this.fieldService = fieldService;
        this.abilityService = abilityService;
        this.tokenService = tokenService;
    }

    private Data getData(UUID playerId, int beeIndex) {
        var id = "bee-token-%s".formatted(beeIndex);
        var cache = cacheManager.getCache(playerId.toString());
        assert cache != null;
        var data = cache.get(id, Data.class);

        if (data == null) {
            data = new Data();
            cache.put(id, data);
        }

        return data;
    }

    private AreaData getAreaData(UUID playerId) {
        var cache = cacheManager.getCache(playerId.toString());
        assert cache != null;
        var data = cache.get("bee-token-area", AreaData.class);
        if (data == null) {
            data = new AreaData();
            cache.put("bee-token-area", data);
        }
        return data;
    }

    private void updateCooldown(Data data) {
        var cooldown = RandomUtils.nextInt(MIN, MAX);
        data.setNext(TimeUtil.millis() + cooldown * 1_000L);
    }

    private AbstractAbility.AbilityType getAbilityType(User user) {
        var field = fieldService.getField(user);
        AbstractAbility.AbilityType abilityType = null;

        if (field == null && !user.getTargetMobs().isEmpty()) {
            abilityType = AbstractAbility.AbilityType.ATTACK;
        } else if (field != null) {
            abilityType = user.getTargetMobs().isEmpty() ?
                    AbstractAbility.AbilityType.POLLEN :
                    AbstractAbility.AbilityType.ATTACK;
        }

        return abilityType;
    }

    private void updateLocations(Player player, AreaData data) {
        var playerLocation = player.getLocation();
        var world = playerLocation.getWorld();
        var blockKey = playerLocation.toBlockKey();
        var current = TimeUtil.millis();
        var sameBlock = world.getUID().equals(data.getLastAreaWorldId()) &&
                blockKey == data.getLastAreaBlockKey();
        var refreshInterval = sameBlock ? STATIONARY_AREA_REFRESH : MOVING_AREA_REFRESH;
        if (current - data.getLastArea() < refreshInterval) return;

        data.setLastArea(current);
        data.setLastAreaWorldId(world.getUID());
        data.setLastAreaBlockKey(blockKey);

        var area = BlockUtils.getVolume(playerLocation, SPAWN_RADIUS);
        var flowerBlocks = new ArrayList<Location>(area.size());
        var passableBlocks = new ArrayList<Location>(area.size());
        var playerVec = new Vec3D(playerLocation.getX(), playerLocation.getY() + player.getEyeHeight(), playerLocation.getZ());
        var nmsWorld = WorldUtil.getNMSWorld(world);

        for (var location : area) {
            if (fieldService.getFlowerBlock(location) != null) {
                flowerBlocks.add(location);
            }

            var v2 = new Vec3D(location.getX(), location.getY(), location.getZ());
            var result = nmsWorld.rayTrace(playerVec, v2, false, true, false);
            if (result == null) {
                passableBlocks.add(location);
            }
        }

        passableBlocks.sort(Comparator.comparingDouble(Location::getY));
        data.setPassableBlocks(passableBlocks);
        data.setFlowerBlocks(flowerBlocks);
    }

    @Override
    protected V3 getToken(UUID playerId, int beeIndex) {
        var data = getData(playerId, beeIndex);
        var areaData = getAreaData(playerId);

        if (data.getToken() != null) return data.getTarget();
        if (data.getNext() > TimeUtil.millis()) return null;

        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        if (gamePlayer == null) return null;

        var player = gamePlayer.getPlayer();
        if (player == null) return null;

        var abilityType = getAbilityType(gamePlayer);
        if (abilityType == null) return null;

        updateLocations(player, areaData);

        var area = abilityType == AbstractAbility.AbilityType.POLLEN ?
                areaData.getFlowerBlocks() : areaData.getPassableBlocks();
        if (area == null || area.size() < MIN_AREA_SIZE) {
            return null;
        }

        var bee = gamePlayer.getBees().get(beeIndex);
        var ability = abilityService.getAbility(bee, abilityType);
        if (ability == null) return null;

        updateCooldown(data);

        var location = RandomUtil.getRandomElement(area);
        var tokenPosition = new V3(location.getX(), location.getY(), location.getZ());
        data.setTarget(tokenPosition);

        var token = abilityService.createToken(gamePlayer, bee, ability, tokenPosition);
        data.setToken(token);

        return tokenPosition;
    }

    @Override
    protected void spawnToken(UUID playerId, int beeIndex) {
        var data = getData(playerId, beeIndex);
        var token = data.getToken();
        token.setTokenSpawned(true);
        token.setSpawnTime(TimeUtil.millis());
        tokenService.spawnToken(token, beeIndex);
        data.setToken(null);
    }

    @Setter
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class Data {

        long next = TimeUtil.millis();
        V3 target;
        AbstractAbility token;
    }

    @Setter
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class AreaData {

        long lastArea;
        UUID lastAreaWorldId = new UUID(0, 0);
        long lastAreaBlockKey = Long.MIN_VALUE;
        List<Location> flowerBlocks;
        List<Location> passableBlocks;

    }

}
