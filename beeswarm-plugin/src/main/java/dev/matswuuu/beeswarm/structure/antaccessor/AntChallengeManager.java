package dev.matswuuu.beeswarm.structure.antaccessor;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobAttackUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.mob.enemy.ant.Ant;
import dev.matswuuu.beeswarm.mob.enemy.ant.fire.FireAnt;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AntChallengeManager implements Listener {

    @Getter
    Map<UUID, PlayerAntChallengeData> active = new HashMap<>();
    BeeSwarmWorldService beeSwarmWorldService;
    AntChallengeConfiguration antChallengeConfiguration;
    ObjectMapper objectMapper;
//    EnemyMobManager enemyMobManager;
//    AmuletManager amuletManager;


    @EventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        var user = event.getGamePlayer();
        var data = active.get(user.getId());
        if (data == null) {
            event.setCancelled(event.getField().equals(antChallengeConfiguration.getAntField()));
            return;
        }

        var pollen = event.getPollen();
        var collected = data.getCollected();
        var required = data.getRequired();

        if (collected + pollen >= required) {
            data.setRound(data.getRound() + 1)
                    .setRequired(required + antChallengeConfiguration.getRequirementPerRound())
                    .setCollected(0);
            startNewRound(user);
        } else {
            data.setCollected((long) (collected + pollen));
        }
    }

    @GenericEventHandler
    public void onUserDefeatAnt(UserDefeatEnemyMobEvent<Ant> event) {
        var user = event.getGamePlayer();
        var data = active.get(user.getId());
        if (data != null) data.setScore(data.getScore() + 1);
    }

    @GenericEventHandler
    public void onUserDefeatFireAnt(UserDefeatEnemyMobEvent<FireAnt> event) {
        event.getMob().clearBlocks(event.getPlayer());
    }

    public void start(User user) {
        active.put(user.getId(), new PlayerAntChallengeData());

        var player = user.getPlayer();
        var antField = antChallengeConfiguration.getAntField();
        var mid = antField.getBoundingBox().getMid().clone().add(0, 1, 0);
        player.teleport(mid);

        startNewRound(user);
    }

    public void end(User user) {
        var data = active.remove(user.getId());
        if (data == null) return;

        beeSwarmWorldService.teleportToSpawn(user, "start");

        var ants = data.getAnts();
        user.getTargetMobs().removeAll(ants);
        for (var ant : ants)
            new EnemyMobDieEvent<>(user, ant).callEvent();

        var score = data.getScore();
//        var amulet = rewards.floorEntry(score).getValue();

//        amuletManager.createAmulet(amulet, user);
    }

    private void startNewRound(User user) {
        var data = active.get(user.getId());
        var round = data.getRound();
        var required = data.getRequired();

        ModTransferManager.get().send(ModTransferChannel.ANT_CHALLENGE_NEW_ROUND,
                user, round, required
        );

        var antField = antChallengeConfiguration.getAntField();
        var ants = spawnAnts(user.getPlayer(), antField.getArea(), round);
        user.getTargetMobs().addAll(ants);
        ModTransferManager.get().send("bss:create-ants", user, ants);

//        if (!data.isLawnmowerAlive() && (round >= 8))
//            spawnLawnmower(user);
    }

    @SneakyThrows
    private Set<Ant> spawnAnts(Player player, List<FlowerBlock> area, int round) {
        var createdAnts = new HashSet<Ant>();

        var jsons = antChallengeConfiguration.getAntsJson();
        for (var e : antChallengeConfiguration.getWaves().entrySet()) {
            if (round % e.getKey() != 0) continue;

            for (var e2 : e.getValue().entrySet()) {
                var entry = jsons.get(e2.getKey());
                var antClass = entry.getKey();
                var json = entry.getValue().toString();

                for (int i = 0; i < e2.getValue(); i++) {
                    var ant = (Ant) objectMapper.readValue(json, antClass);
                    ant.setLevel(round / 3 + 1);
                    var entity = ant.createEntity(RandomUtil.getRandomElement(area).getLocation());
                    entity.setTarget(player);
                    createdAnts.add(ant);
                }
            }
        }

        return createdAnts;
    }

    private void spawnLawnmower(User user) {
//        var uuid = user.getId();
//        var container = active.get(uuid);
//        var lawnmower = gsonManager.getGson(gsonManager.getCacheJson("lawnmower").getFirst(), Lawnmower.class);
//
//        container.setLawnmowerAlive(true);
//
//        var texture = Utils.getTexturedItemStack(lawnmower.getName());
//        var entryList = new ArrayList<>(doors.entrySet());
//        var random = new Random();
//        var doorsEntry = entryList.get(random.nextInt(doors.size()));
//        var first = doorsEntry.getKey();
//        var opposite = doorsEntry.getValue();
//
//        int[] l1;
//        int[] l2;
//        if (random.nextBoolean()) {
//            l1 = first;
//            l2 = opposite;
//        } else {
//            l1 = opposite;
//            l2 = first;
//        }
//
//        var baseSpeed = lawnmower.getSpeed();
//        var speedMultiplier = container.getRound() / 15;
//
//        new AdvancedModTransfer()
//                .writeItem(texture)
//                .writeDouble(baseSpeed + baseSpeed * speedMultiplier)
//                .writeFloat(lawnmower.getWidth())
//                .writeFloat(lawnmower.getHeight())
//                .writeInt(l1[0])
//                .writeInt(l1[1])
//                .writeInt(l1[2])
//                .writeInt(l2[0])
//                .writeInt(l2[1])
//                .writeInt(l2[2])
//                .send("bss:spawn_lawnmower", user);
    }

//    private void lawnmowerArrive(Player player, AdvancedModTransfer data) {
//        var user = userDataService.getUser(player);
//        var uuid = user.getId();
//        if (!active.containsKey(uuid)) return;
//
//        var container = active.get(uuid);
//
//        container.setLawnmowerAlive(false);
//        spawnLawnmower(user);
//    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        end(event.getGamePlayer());
    }

}
