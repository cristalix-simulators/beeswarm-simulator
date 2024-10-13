package dev.matswuuu.beeswarm.structure.antaccessor;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.item.amulet.AmuletManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.Ant;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.regular.RegularAnt;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AntChallengeManager {

    @Getter
    Map<UUID, PlayerAntChallengeData> active = new HashMap<>();
    @Lazy
    BeeSwarmWorldService beeSwarmWorldService;
    @Qualifier("antChallengeConfiguration")
    AntChallengeConfiguration configuration;
    ObjectMapper objectMapper;
    AmuletManager amuletManager;

    @GenericEventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        event.setCancelled(event.getField().equals(configuration.getAntField()));

        var user = event.getGamePlayer();
        var data = active.get(user.getId());
        if (data == null) return;

        var pollen = event.getPollen();
        var collected = data.getCollected();
        var required = data.getRequired();

        if (collected + pollen >= required) {
            data.setRound(data.getRound() + 1)
                    .setRequired(required + configuration.getRequirementPerRound())
                    .setCollected(0);
            startNewRound(user);
        } else {
            data.setCollected((long) (collected + pollen));
        }
    }

    @GenericEventHandler
    public void onUserDefeatAnt(UserDefeatEnemyMobEvent<Ant> event) {
        var data = active.get(event.getGamePlayer().getId());
        data.getAnts().remove(event.getMob());
        data.setScore(data.getScore() + 1);
    }

    public void start(User user) {
        var duration = configuration.getDuration().toMillis();
        active.put(user.getId(), new PlayerAntChallengeData(duration, configuration.getRequirementPerRound()));

        var antField = configuration.getAntField();
        var mid = antField.getBoundingBox().getMid().clone().add(0, 1, 0);
        user.getPlayer().teleport(mid);

        startNewRound(user);
        ModTransferManager.get().send(ModTransferChannel.ANT_CHALLENGE_START, user, duration);
    }

    public void end(User user) {
        var data = active.remove(user.getId());
        if (data == null) return;

        beeSwarmWorldService.teleportToSpawn(user, "start");

        for (var ant : data.getAnts())
            new EnemyMobDieEvent<>(user, ant).callEvent();

        var lawnmower = data.getLawnmower();
        if (lawnmower != null) {
            var lawnmowerEntity = lawnmower.getEntity();
            if (lawnmowerEntity != null) lawnmowerEntity.die();
            ModTransferManager.get().send(ModTransferChannel.REMOVE_ENTITY, user, lawnmower.getUuid());
        }

        ModTransferManager.get().send(ModTransferChannel.ANT_CHALLENGE_END, user);

        var score = data.getScore();
        user.getLeaderboardData().compute(
                LeaderboardKey.ANT_CHALLENGE_SCORE, (_, v) -> v == null ? score : v > score ? v : score);

        var amulet = configuration.getRewards().floorEntry(score + 1).getValue();
        amuletManager.createAmulet(user, amulet);
    }

    private void startNewRound(User user) {
        var data = active.get(user.getId());
        var round = data.getRound();

        ModTransferManager.get().send(
                ModTransferChannel.ANT_CHALLENGE_NEW_ROUND, user, round, data.getRequired());

        var antField = configuration.getAntField();
        var ants = spawnAnts(user, antField.getArea(), round);

        data.getAnts().addAll(ants);
        ModTransferManager.get().send(
                ModTransferChannel.ANT_CHALLENGE_ANTS_SPAWN, user, ants);
    }

    @SneakyThrows
    private Set<Ant> spawnAnts(User user, List<FlowerBlock> area, int round) {
        var targetMobs = user.getTargetMobs();
        var player = user.getPlayer();
        var createdAnts = new HashSet<Ant>();

        var mid = configuration.getAntField().getBoundingBox().getMid();
        var jsons = configuration.getAntsJson();
        for (var e : configuration.getWaves().entrySet()) {
            if (round % e.getKey() != 0) continue;

            for (var e2 : e.getValue().entrySet()) {
                var entry = jsons.get(e2.getKey());
                var antClass = entry.getKey();
                var json = entry.getValue().toString();

                for (int i = 0; i < e2.getValue(); i++) {
                    var ant = (Ant) objectMapper.readValue(json, antClass);
                    ant.setLevel(round / 3 + 1);
                    if (ant instanceof RegularAnt regularAnt)
                        regularAnt.setMidLocation(mid);

                    targetMobs.add(ant);

                    var entity = ant.createEntity(RandomUtil.getRandomElement(area).getLocation());
                    entity.setTarget(player);
                    createdAnts.add(ant);
                }
            }
        }

        return createdAnts;
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        end(event.getGamePlayer());
    }

}
