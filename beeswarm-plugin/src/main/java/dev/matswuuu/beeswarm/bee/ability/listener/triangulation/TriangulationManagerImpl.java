package dev.matswuuu.beeswarm.bee.ability.listener.triangulation;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.entity.token.TokenService;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.ability.triangulate.TriangulationAbility;
import dev.matswuuu.beeswarm.payload.bee.ability.triangulate.TriangulateActivatePayload;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.user.Calculation;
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
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TriangulationManagerImpl
        implements TriangulationManager, BukkitEventListener<UserCollectTokenEvent<TriangulationAbility>> {

    Table<UUID, Integer, TriangulationData> activeTable = HashBasedTable.create();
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
    public void onEvent(UserCollectTokenEvent<TriangulationAbility> event) {
        var gamePlayer = event.getGamePlayer();
        var token = event.getToken();
        var tokenLocation = token.getLocation();
        var tokenPos = new V3(tokenLocation.getX(), tokenLocation.getY(), tokenLocation.getZ());

        var bee = event.getBee();
        var beeIndex = gamePlayer.getBees().indexOf(bee);

        var removeTime = System.currentTimeMillis() + token.getDuration0().toMillis() * 2;
        var pollenPerBlock = (token.getPollen() + bee.getLevel() * token.getPollenPerLevel())  * gamePlayer.getBees().getAverageLevel();

        var triangleData = new TriangulationData(tokenLocation, token, removeTime, (int) pollenPerBlock);
        activeTable.put(gamePlayer.getId(), beeIndex, triangleData);

        var payload = new TriangulateActivatePayload(beeIndex, tokenPos, token.getDuration());
        messageService.send(gamePlayer.getPlayer(), MessageChannel.TRIANGULATE_ACTIVATE,
                payload, JsonMessageSerializer.class);
    }

    @Override
    public TriangulationData getTriangleData(UUID playerId, int beeIndex) {
        return activeTable.get(playerId, beeIndex);
    }

    @Override
    public void collect(User gamePlayer,
                        TriangulationData triangulationData,
                        int beeIndex,
                        V3 beePos) {
        var bee = gamePlayer.getBees().get(beeIndex);
        activeTable.remove(gamePlayer.getId(), beeIndex);

        var loc1 = triangulationData.tokenLoc();
        var loc2 = gamePlayer.getPlayer().getLocation();
        loc2.setY(loc2.getY());
        var loc3 = new Location(loc1.getWorld(), beePos.getX(), loc1.getY(), beePos.getZ());

        var blocks = WorldUtil.getTriangleBlocks(loc1, loc2, loc3);
        var calculation = new Calculation();
        calculation.setFunction(_ -> CalculationUtil.calculate(
                gamePlayer,
                Map.of(),
                Set.of(StatName.BEE_POLLEN, StatName.BOMB_POLLEN),
                Set.of(gamePlayer.hasPerk(Perk.DOUBLE_POLLEN) ? 4D : 1D),
                triangulationData.pollenPerBlock()
        ));
        calculation.setInstantStats(StatName.INSTANT_BOMB_CONVERSION);
        pollenManager.collectPollen(
                gamePlayer,
                fieldService.getFlowerBlocks(blocks),
                calculation,
                bee,
                triangulationData.ability()
        );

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
