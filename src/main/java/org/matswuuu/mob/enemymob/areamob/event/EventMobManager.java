package org.matswuuu.mob.enemymob.areamob.event;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.mob.EventMobDefeatedEvent;
import org.matswuuu.event.mob.UserAttackEnemyMobEvent;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class EventMobManager implements Manager {

    UserRepository userRepository;
    ItemManager itemManager;
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;

    public void addMob(EventMob mob) {
        enemyMobManager.addEventMob(mob);
        updateTargetLocation(mob);
    }

    private void sendTarget(EventMob mob, Collection<? extends Player> players) {
        val targetLocation = mob.getTargetLocation();
        new AdvancedModTransfer()
                .writeUUID(mob.getUuid())
                .writeInt(targetLocation.getX())
                .writeInt(targetLocation.getY())
                .writeInt(targetLocation.getZ())
                .sendToPlayers("bss:event_set_target", players);
    }

    private void updateTargetLocation(EventMob mob) {
        val targetLocation = mob.getField().getRandomFlowerBlock();
        val players = mob.getActivePlayers();

        mob.setTargetLocation(targetLocation);
        sendTarget(mob, players);
    }

    public int countMobHealth() {
        var health = 2_000;

        for (val user : userRepository.getOnlineUsers()) {
            val bees = user.getBees();

            var total = 0;
            for (val b : bees.values()) {
                if (b != null) total += b.getLevel();
            }

            health += total * bees.size();
        }

        return health;
    }

    public void spawnEventMob(EventMob mob, Player player) {
        User user = player.getBungeePlayer();
        enemyMobManager.addTargetMob(user, mob);

        val mid = fieldManager.getMid(mob.getField());

        var name = mob.getName();
        name = name.substring(0, name.length() - 2);

        new AdvancedModTransfer()
                .writeUUID(mob.getUuid())
                .writeItem(Utils.getTexturedEntityItemStack(name))
                .writeInt(mob.getMaxHealth())
                .writeDouble(mob.getSpeed())
                .writeFloat(mob.getWidth())
                .writeFloat(mob.getHeight())
                .writeInt(mid.getBlockX())
                .writeInt(mid.getBlockY())
                .writeInt(mid.getBlockZ())
                .writeBoolean(mob.isGifted())
                .send("bss:spawn_event_mob", player);

        sendTarget(mob, List.of(player));
    }

    public void removeEventMob(EventMob mob, Collection<? extends Player> players) {
        for (val player : players) {
            User user = player.getBungeePlayer();
            enemyMobManager.removeTargetMob(user, mob);
        }

        new AdvancedModTransfer()
                .writeUUID(mob.getUuid())
                .sendToPlayers("bss:remove_event_mob", players);
    }

    @EventHandler
    public void onEventModDefeated(EventMobDefeatedEvent event) {
        val mob = event.getMob();

        removeEventMob(mob, mob.getActivePlayers());
        enemyMobManager.removeEventMob(mob);
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        val user = event.getUser();
        val uuid = user.getUuid();

        for (val mob : enemyMobManager.getEventMobs().values())
            mob.removeActive(uuid);
    }

    @EventHandler
    public void onUserAttackEnemyMob(UserAttackEnemyMobEvent event) {
        if (!(event.getMob() instanceof EventMob mob)) return;

        val uuid = event.getUser().getUuid();
        val damage = event.getDamage();
        mob.addAttackerDamage(uuid, damage);
    }

    public void giveReward(EventMob mob, Map<String, int[]> reward, int giftedBonus) {
        if (mob == null) return;

        val maxHealth = mob.getMaxHealth();
        for (val e : mob.getAttackers().entrySet()) {
            val player = Bukkit.getPlayer(e.getKey());
            if (!player.isOnline()) continue;

            val damage = e.getValue();
            for (val e1 : reward.entrySet()) {
                val amount = e1.getValue();
                val percent = 100 / amount.length;

                val map = new TreeMap<Integer, Integer>();
                for (var i = 0; i < amount.length; i++)
                    map.put(percent * (i + 1), amount[i]);

                val entry = map.floorEntry(damage / maxHealth);

                if (entry != null) {
                    User user = player.getBungeePlayer();
                    userRepository.changeItemAmount(user, e1.getKey(),
                            entry.getValue() + (mob.isGifted() ? giftedBonus : 0));
                }
            }
        }
    }

    @RepeatingTask(period = 20)
    public class Updater extends BukkitRunnable {

        @Override
        public void run() {
            val random = new Random();

            for (val e : new HashSet<>(enemyMobManager.getEventMobs().entrySet())) {
                val mob = e.getValue();
                if (40 >= random.nextInt(100)) updateTargetLocation(mob);

                for (val user : userRepository.getOnlineUsers()) {
                    val uuid = user.getUuid();
                    val player = user.getPlayer();
                    val isOnArea = mob.getArea().contains(player.getLocation());

                    if (isOnArea && !mob.hasActive(uuid)) {
                        mob.addActive(uuid);
                        spawnEventMob(mob, player);
                    } else if (!isOnArea) {
                        mob.removeActive(uuid);
                        removeEventMob(mob, List.of(player));
                    }
                }

                new AdvancedModTransfer()
                        .writeUUID(e.getKey())
                        .writeInt(mob.getHealth())
                        .sendToPlayers("bss:event_health", mob.getActivePlayers());
            }
        }

    }

}
