package dev.matswuuu.beeswarm.mob.enemymob.areamob.event;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMobManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EventMobManager implements Listener {

    GamePlayerService gamePlayerService;
    UserRepository userRepository;
    FieldService fieldService;
    EnemyMobManager enemyMobManager;


    Map<UUID, EventMob> mobs = new HashMap<>();

    public void spawnMob(EventMob mob) {
        mobs.put(mob.getUuid(), mob);
    }

    public void removeMob(EventMob mob) {

    }



//    public void addMob(EventMob mob) {
////        enemyMobManager.addEventMob(mob);
//        updateTargetLocation(mob);
//    }
//
//    private void sendTarget(EventMob mob, Collection<? extends Player> players) {
//        var targetLocation = mob.getTargetLocation().getLocation();
////        new AdvancedModTransfer()
////                .writeUUID(mob.getUuid())
////                .writeInt(targetLocation.getBlockX())
////                .writeInt(targetLocation.getBlockY())
////                .writeInt(targetLocation.getBlockZ())
////                .sendToPlayers("bss:event_set_target", players);
//    }
//
//    private void updateTargetLocation(EventMob mob) {
//        var targetLocation = mob.getField().getRandomFlowerBlock();
//        var players = mob.getActivePlayers();
//
//        mob.setTargetLocation(targetLocation);
//        sendTarget(mob, players);
//    }
//
    public int countMobHealth(Field field, int health) {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var bees = user.getBees();
            var total = bees.stream()
                    .filter(Objects::nonNull)
                    .mapToInt(Bee::getLevel)
                    .sum();
            health += total * bees.size();
        }

        return health * field.getBeesRequired() / 10;
    }
//
//    public void spawnEventMob(EventMob mob, Player player) {
//        User user = player.getBungeePlayer();
//        enemyMobManager.addTargetMob(user, mob);
//
//        var mid = fieldService.getMid(mob.getField());
//
////        new AdvancedModTransfer()
////                .writeUUID(mob.getUuid())
////                .writeItem(Utils.getProfileSkull(mob.getName()))
////                .writeInt(mob.getMaxHealth())
////                .writeDouble(mob.getSpeed())
////                .writeFloat(mob.getWidth())
////                .writeFloat(mob.getHeight())
////                .writeInt(mid.getBlockX())
////                .writeInt(mid.getBlockY())
////                .writeInt(mid.getBlockZ())
////                .writeBoolean(mob.isGifted())
////                .send("bss:spawn_event_mob", player);
//
//        sendTarget(mob, List.of(player));
//    }
//
//    public void removeEventMob(EventMob mob, Collection<? extends Player> players) {
//        for (var player : players) {
//            User user = player.getBungeePlayer();
//            enemyMobManager.removeTargetMob(user, mob);
//        }
//
////        new AdvancedModTransfer()
////                .writeUUID(mob.getUuid())
////                .sendToPlayers("bss:remove_event_mob", players);
//    }
//
//    @EventHandler
//    public void onEventModDefeated(EventMobDefeatedEvent event) {
//        var mob = event.getMob();
//
//        removeEventMob(mob, mob.getActivePlayers());
//        enemyMobManager.removeEventMob(mob);
//    }
//
//    @EventHandler
//    public void onUserQuit(GamePlayerQuitEvent<User> event) {
//        var user = event.getGamePlayer();
//        var uuid = user.getId();
//
//        for (var mob : enemyMobManager.getEventMobs().values())
//            mob.removeActive(uuid);
//    }
//
//    @EventHandler
//    public void onUserAttackEnemyMob(UserAttackEnemyMobEvent event) {
//        if (!(event.getMob() instanceof EventMob mob)) return;
//
//        var uuid = event.getGamePlayer().getId();
//        var damage = event.getDamage();
//        mob.addAttackerDamage(uuid, damage);
//    }
//
//    public void giveReward(EventMob mob, Map<String, int[]> reward, int giftedBonus) {
//        if (mob == null) return;
//
//        var maxHealth = mob.getMaxHealth();
//        for (var e : mob.getAttackers().entrySet()) {
//            var player = Bukkit.getPlayer(e.getKey());
//            if (!player.isOnline()) continue;
//
//            var damage = e.getValue();
//            for (var e1 : reward.entrySet()) {
//                var amount = e1.getValue();
//                var percent = 100 / amount.length;
//
//                var map = new TreeMap<Integer, Integer>();
//                for (var i = 0; i < amount.length; i++)
//                    map.put(percent * (i + 1), amount[i]);
//
//                var entry = map.floorEntry(damage / maxHealth);
//
//                if (entry != null) {
//                    User user = player.getBungeePlayer();
//                    userRepository.changeItemAmount(user, e1.getKey(),
//                            entry.getValue() + (mob.isGifted() ? giftedBonus : 0));
//                }
//            }
//        }
//    }
//
//    public class Updater extends BukkitRunnable {
//
//        @Override
//        public void run() {
//            var random = new Random();
//
//            for (var e : new HashSet<>(enemyMobManager.getEventMobs().entrySet())) {
//                var mob = e.getValue();
//                if (40 >= random.nextInt(100)) updateTargetLocation(mob);
//
//                for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
//                    var uuid = user.getId();
//                    var player = user.getPlayer();
//                    var isOnArea = mob.getArea().contains(player.getLocation());
//
//                    if (isOnArea && !mob.hasActive(uuid)) {
//                        mob.addActive(uuid);
//                        spawnEventMob(mob, player);
//                    } else if (!isOnArea) {
//                        mob.removeActive(uuid);
//                        removeEventMob(mob, List.of(player));
//                    }
//                }
////
////                new AdvancedModTransfer()
////                        .writeUUID(e.getKey())
////                        .writeInt(mob.getHealth())
////                        .sendToPlayers("bss:event_health", mob.getActivePlayers());
//            }
//        }
//
//    }

}
