package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobAttackUserEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.mob.enemymob.ant.Ant;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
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
    FieldService fieldService;
    AntChallengeConfiguration antChallengeConfiguration;
//    EnemyMobManager enemyMobManager;
//    AmuletManager amuletManager;

    @EventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        var user = event.getGamePlayer();
        var uuid = user.getId();
        var data = active.get(uuid);
        if (data == null) {
            event.setCancelled(event.getField().equals(antChallengeConfiguration.getAntField()));
            return;
        }

        var pollen = event.getPollen();
        var collected = data.getCollected();
        var required = data.getRequired();

        if (collected + pollen >= required) {
            var newRound = data.getRound() + 1;
            var newRequired = required + 2_000;

            data.setRound(newRound);
            data.setRequired(newRequired);
            data.setCollected(0);

            startNewRound(user);
        } else {
            data.setCollected((long) (collected + pollen));
        }
    }

    @EventHandler
    public void onEnemyMobAttackUser(EnemyMobAttackUserEvent event) {
//        var mob = event.getMob();
//        if (!(mob instanceof Ant)) return;
//
//        var user = event.getGamePlayer();
//        var player = user.getPlayer();
//        if (mob.getName().equals("fire_ant")) player.setFireTicks(20 * 3);
    }

    public void start(User user) {
        active.put(user.getId(), new PlayerAntChallengeData());

        var player = user.getPlayer();
        var antField = antChallengeConfiguration.getAntField();
        var mid = antField.getBoundingBox().getMid().clone().add(0, 1, 0);
        player.teleport(mid);

        startNewRound(user);
    }

    private void end(User user) {
//        new AdvancedModTransfer().send("bss:ant_time_end", user);

        var container = active.remove(user.getId());
        beeSwarmWorldService.teleportToSpawn(user, "start");

        var score = container.getScore();
//        var amulet = rewards.floorEntry(score).getValue();

//        amuletManager.createAmulet(amulet, user);
    }

    private void startNewRound(User user) {
        var data = active.get(user.getId());
        var round = data.getRound();
        var required = data.getRequired();

        var random = new Random();
        var antField = antChallengeConfiguration.getAntField();
        var area = antField.getArea();
        var mobs = createAnts(round);
//
//        var outData = new AdvancedModTransfer()
//                .writeInt(round)
//                .writeLong(required);
//
//        for (var e : mobs.entrySet()) {
//            var mob = e.getValue();
//            var loc = area.get(random.nextInt(area.size())).getLocation();
//
//            outData.writeUUID(e.getKey())
//                    .writeItem(Utils.getProfileSkull("enemy/" + mob.getName()))
//                    .writeInt(loc.getBlockX())
//                    .writeInt(loc.getBlockY() + 1)
//                    .writeInt(loc.getBlockZ())
//                    .writeInt(mob.getMaxHealth())
//                    .writeDouble(mob.getSpeed())
//                    .writeFloat(mob.getWidth())
//                    .writeFloat(mob.getHeight());
//
////            enemyMobManager.addTargetMob(user, mob);
//        }
//
//        outData.send("bss:ant_new_round", user);

        if (!data.isLawnmowerAlive() && (round >= 8))
            spawnLawnmower(user);
    }

    private Map<UUID, Ant> createAnts(int round) {
        var ants = new HashMap<UUID, Ant>();

//        for (var e : antPerRound.entrySet()) {
//            if (round % e.getKey() != 0) continue;
//
//            for (var e1 : e.getValue().entrySet())
//                for (int i = 0; i < e1.getValue(); i++) {
//                    var ant = gsonManager.getGson(e1.getKey(), Ant.class);
//                    ants.put(ant.getUuid(), ant);
//                }
//        }

        return ants;
    }

//    @EventHandler
//    private void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
//        if (!(event.getMob() instanceof Ant)) return;
//
//        var user = event.getGamePlayer();
//        var container = active.get(user.getId());
//        if (container != null) container.setScore(container.getScore() + 1);
//    }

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

//    @EventHandler
//    public void onUserQuit(GamePlayerQuitEvent<User> event) {
//        var user = event.getGamePlayer();
//        active.remove(user.getId());
//    }
//

}
