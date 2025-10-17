package dev.matswuuu.beeswarm.bee.ability.listener.triangulate;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Table;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.ability.triangulate.TriangulateAbility;
import dev.matswuuu.beeswarm.payload.bee.ability.triangulate.TriangulateActivatePayload;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.sprukkit.util.WorldUtil;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TriangulateManagerImpl
        implements TriangulateManager, BukkitEventListener<UserCollectTokenEvent<TriangulateAbility>> {

    Table<UUID, Integer, TriangleData> activeTable = HashBasedTable.create();
    FieldService fieldService;
    PollenManager pollenManager;
    TokenService tokenService;
    MessageService messageService;

    public static boolean isTrianglePoint(Location point,
                                          Vector a, Vector b, Vector c,
                                          double maxDistance) {
        var p = point.toVector();

        // Step 1: compute normal
        var ab = b.clone().subtract(a);
        var ac = c.clone().subtract(a);
        var normal = ab.clone().crossProduct(ac);

        if (normal.lengthSquared() == 0) {
            // Degenerate triangle, just check distance to vertices
            return p.distanceSquared(a) <= maxDistance * maxDistance
                    || p.distanceSquared(b) <= maxDistance * maxDistance
                    || p.distanceSquared(c) <= maxDistance * maxDistance;
        }

        var n = normal.clone().normalize();

        // Step 2: project point onto triangle plane
        var distToPlane = (p.clone().subtract(a)).dot(n);
        var proj = p.clone().subtract(n.clone().multiply(distToPlane));

        // Step 3: check if projection lies inside triangle
        if (WorldUtil.isPointInTriangle(proj, a, b, c)) {
            return Math.abs(distToPlane) <= maxDistance;
        }

        // Step 4: otherwise, check distance to triangle edges
        var d1 = distancePointToSegment(p, a, b);
        var d2 = distancePointToSegment(p, b, c);
        var d3 = distancePointToSegment(p, c, a);

        return d1 <= maxDistance || d2 <= maxDistance || d3 <= maxDistance;
    }

    private static double distancePointToSegment(Vector p, Vector a, Vector b) {
        var ab = b.clone().subtract(a);
        var ap = p.clone().subtract(a);

        var abLen2 = ab.lengthSquared();
        if (abLen2 == 0) return p.distance(a);

        var t = ap.dot(ab) / abLen2;
        t = Math.max(0, Math.min(1, t));

        var closest = a.clone().add(ab.multiply(t));
        return p.distance(closest);
    }

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    @Override
    public void update() {
        var current = System.currentTimeMillis();
        activeTable.cellSet().removeIf(cell -> {
            var gamePlayer = GamePlayerUtil.<User>getGamePlayer(cell.getRowKey());
            if (gamePlayer == null) return true;
            var triangleData = cell.getValue();
            assert triangleData != null;
            return current >= triangleData.removeTime();
        });
    }

    @Override
    public void onEvent(UserCollectTokenEvent<TriangulateAbility> event) {
        var gamePlayer = event.getGamePlayer();
        var token = event.getToken();
        var tokenLocation = token.getLocation();
        var tokenPos = new V3(tokenLocation.getX(), tokenLocation.getY(), tokenLocation.getZ());

        var bee = event.getBee();
        var beeIndex = gamePlayer.getBees().indexOf(bee);

        var removeTime = System.currentTimeMillis() + token.getDuration0().toMillis();
        var pollenPerBlock = token.getPollen() + bee.getLevel() * token.getPollenPerLevel();

        var triangleData = new TriangleData(tokenLocation, removeTime, pollenPerBlock);
        activeTable.put(gamePlayer.getId(), beeIndex, triangleData);

        var payload = new TriangulateActivatePayload(beeIndex, tokenPos, token.getDuration());
        messageService.send(gamePlayer.getPlayer(), MessageChannel.TRIANGULATE_ACTIVATE,
                payload, JsonMessageSerializer.class);
    }

    @Override
    public TriangleData getTriangleData(UUID playerId, int beeIndex) {
        return activeTable.get(playerId, beeIndex);
    }

    @Override
    public void collect(User gamePlayer, TriangleData triangleData,
                        int beeIndex, V3 beePos) {
        activeTable.remove(gamePlayer.getId(), beeIndex);

        var loc1 = triangleData.tokenLoc();
        var loc2 = gamePlayer.getPlayer().getLocation();
        loc2.setY(loc2.getY());
        var loc3 = new Location(loc1.getWorld(), beePos.getX(), loc1.getY(), beePos.getZ());

        var blocks = WorldUtil.getTriangleBlocks(loc1, loc2, loc3);
        var pollen = triangleData.pollenPerBlock() * gamePlayer.getBees().getAverageLevel();;
        for (var block : blocks) {
            var flowerBlock = fieldService.getFlowerBlock(block);
            if (flowerBlock == null) continue;

            var collected = CalculationUtil.calculate(
                    gamePlayer,
                    Map.of(),
                    Set.of(StatName.BEE_POLLEN, StatName.BOMB_POLLEN),
                    Set.of(gamePlayer.getSubscriptions().containsKey("double_pollen") ? 2D : 1D),
                    pollen
            );
            pollenManager.collectPollen(gamePlayer, flowerBlock, collected,
                    List.of(StatName.INSTANT_BOMB_CONVERSION));
            flowerBlock.decrease(Integer.MAX_VALUE);
        }

        var vec1 = loc1.toVector();
        var vec2 = loc2.toVector();
        var vec3 = loc3.toVector();
        var tokens = tokenService.getActiveTokens(gamePlayer, token ->
                isTrianglePoint(token.getLocation(), vec1, vec2, vec3, 1));
        if (!tokens.isEmpty()) {
            tokenService.collect(gamePlayer, tokens);
            tokenService.removeClientTokens(gamePlayer, tokens);
        }
    }

}
