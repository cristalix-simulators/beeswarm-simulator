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

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServerBeeAbilityHandler extends BeeAbilityHandler {

    // todo: move to config
    private static final int MIN = 10;
    private static final int MAX = 45;
    private static final int SPAWN_RADIUS = 6;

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

    private void updateLocations(Player player, Data data) {
        var current = TimeUtil.millis();
        if (current - data.getLastArea() < 500) return;
        data.setLastArea(current);

        var playerLocation = player.getLocation();
        var area = BlockUtils.getVolume(
                playerLocation.clone().add(-SPAWN_RADIUS, 0, -SPAWN_RADIUS),
                playerLocation.clone().add(SPAWN_RADIUS, 0, SPAWN_RADIUS)
        );
        var flowerBlocks = area.stream()
                .filter(b -> fieldService.getFlowerBlock(b) != null)
                .collect(Collectors.toList());
        var playerVec = new Vec3D(playerLocation.getX(), playerLocation.getY() + player.getEyeHeight(), playerLocation.getZ());

        var passableBlocks = area.stream()
                .filter(location -> {
                    var nmsWorld = WorldUtil.getNMSWorld(location.getWorld());
                    var v2 = new Vec3D(location.getX(), location.getY(), location.getZ());
                    var result = nmsWorld.rayTrace(playerVec, v2, false, true, false);
                    return result == null;
                })
                .sorted(Comparator.comparingDouble(Location::getY))
                .collect(Collectors.toList());
        data.setPassableBlocks(passableBlocks);
        data.setFlowerBlocks(flowerBlocks);
    }

    @Override
    protected V3 getToken(UUID playerId, int beeIndex) {
        var data = getData(playerId, beeIndex);

        if (data.getToken() != null) return data.getTarget();
        if (data.getNext() > TimeUtil.millis()) return null;

        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        var abilityType = getAbilityType(gamePlayer);
        if (abilityType == null) return null;

        updateLocations(gamePlayer.getPlayer(), data);

        var area = abilityType == AbstractAbility.AbilityType.POLLEN ?
                data.getFlowerBlocks() : data.getPassableBlocks();
        if (area == null || area.size() < Math.pow(SPAWN_RADIUS, 2) - SPAWN_RADIUS * 2) {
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

        long lastArea;
        List<Location> flowerBlocks;
        List<Location> passableBlocks;

    }

}
