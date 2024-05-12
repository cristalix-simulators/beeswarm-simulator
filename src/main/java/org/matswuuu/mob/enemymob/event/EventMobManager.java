package org.matswuuu.mob.enemymob.event;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.mob.EventMobDefeatedEvent;
import org.matswuuu.field.FieldManager;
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
public class EventMobManager implements InitializableManager {

    UserRepository userRepository;
    ItemManager itemManager;
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerPlayerChannel("bss:event_rem_target", this::removeTargetLocation);
    }

    public void spawnEventMob(EventMob mob, Collection<? extends Player> players) {
        val texture = Utils.getTexturedItemStack(mob.getName());
        val field = mob.getField();
        val mid = fieldManager.getMid(field);

        new AdvancedModTransfer()
                .writeUUID(mob.getUuid())
                .writeString(field.getWorld())
                .writeItem(texture)
                .writeInt(mob.getMaxHealth())
                .writeInt(mob.getDespawnRadius())
                .writeDouble(mob.getSpeed())
                .writeFloat(mob.getWidth())
                .writeFloat(mob.getHeight())
                .writeInt(mid.getBlockX())
                .writeInt(mid.getBlockY())
                .writeInt(mid.getBlockZ())
                .writeBoolean(mob.isGifted())
                .sendToPlayers("bss:spawn_event_mob", players);
    }

    public void addTargetLocation(UUID uuid, Collection<? extends Player> players) {
        val mob = enemyMobManager.getEventMob(uuid);
        val targetLocation = mob.getField().getRandomFlowerBlock();
        mob.setTargetLocation(targetLocation);

        new AdvancedModTransfer()
                .writeUUID(uuid)
                .writeInt(targetLocation.getX())
                .writeInt(targetLocation.getY())
                .writeInt(targetLocation.getZ())
                .sendToPlayers("bss:event_add_target", players);
    }

    public void updateTargetLocation(UUID uuid, Player player) {
        val mob = enemyMobManager.getEventMob(uuid);
        val targetLocation = mob.getTargetLocation();

        new AdvancedModTransfer()
                .writeUUID(uuid)
                .writeInt(targetLocation.getX())
                .writeInt(targetLocation.getY())
                .writeInt(targetLocation.getZ())
                .send("bss:event_add_target", player);
    }

    private void removeTargetLocation(Player player, AdvancedModTransfer data) {
        val uuid = data.readUUID();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        val mob = enemyMobManager.getEventMob(uuid);

        val targetLocation = mob.getTargetLocation();
        if ((targetLocation.getX() == x) && (targetLocation.getY() == y) &&
                (targetLocation.getZ() == z))
            addTargetLocation(uuid, Bukkit.getOnlinePlayers());
        else
            updateTargetLocation(uuid, player);
    }

    public int countMobHealth() {
        var health = 2_000;

        for (val p : Bukkit.getOnlinePlayers()) {
            User user = p.getBungeePlayer();
            val bees = user.getBees();

            var total = 0;
            for (val b : bees.values()) {
                if (b != null) total += b.getLevel();
            }

            health += total * bees.size();
        }

        return health;
    }

    public void removeEventMob(EventMob mob, Collection<? extends Player> players) {
        for (val player : players) {
            User user = player.getBungeePlayer();
            enemyMobManager.removeTargetMob(user, mob);
        }

        val uuid = mob.getUuid();
        enemyMobManager.removeEventMob(mob);

        new AdvancedModTransfer()
                .writeUUID(uuid)
                .sendToPlayers("bss:remove_event_mob", players);
    }

    @EventHandler
    public void onEventModDefeated(EventMobDefeatedEvent event) {
        removeEventMob(event.getMob(), Bukkit.getOnlinePlayers());
    }

    public void giveReward(EventMob mob, Map<String, int[]> reward, int giftedBonus) {
        for (val e : mob.getAttackers().entrySet()) {
            val player = Bukkit.getPlayer(e.getKey());
            if (!player.isOnline()) continue;

            val damage = e.getValue();
            for (val e1 : reward.entrySet()) {
                val amount = e1.getValue();
                val percent = 100 / amount.length;

                val map = new TreeMap<Integer, Integer>();
                for (int i = 0; i < amount.length; i++)
                    map.put(percent * (i + 1), amount[i]);

                val entry = map.floorEntry(damage);
                if (entry != null) {
                    User user = player.getBungeePlayer();
                    userRepository.changeItemAmount(user, itemManager.getItem(e1.getKey()), entry.getValue() + giftedBonus);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        for (val mob : enemyMobManager.getEventMobs().values())
            updateTargetLocation(mob.getUuid(), player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        for (val mob : enemyMobManager.getEventMobs().values())
            enemyMobManager.removeTargetMob(user, mob);
    }

    @RepeatingTask(period = 20)
    public class Updater extends BukkitRunnable {

        @Override
        public void run() {
            val eventMobs = enemyMobManager.getEventMobs();
            for (val e : new HashSet<>(eventMobs.entrySet())) {
                val mob = e.getValue();
                new AdvancedModTransfer()
                        .writeUUID(e.getKey())
                        .writeInt(mob.getHealth())
                        .send("bss:event_health");
            }

            for (val p : Bukkit.getOnlinePlayers()) {
                User user = p.getBungeePlayer();
                val field = fieldManager.getField(user);
                if (field == null) continue;

                for (val mob : new HashSet<>(eventMobs.values())) {
                    val active = mob.getActive();
                    val mobField = mob.getField();

                    val uuid = user.getUuid();
                    if (field.equals(mobField) && !active.contains(uuid)) {
                        active.add(uuid);
                        enemyMobManager.addTargetMob(user, mob);
                        spawnEventMob(mob, List.of(p));
                        updateTargetLocation(mob.getUuid(), p);
                    } else if (!field.equals(mobField)) {
                        active.remove(uuid);
                        removeEventMob(mob, List.of(p));
                    }
                }
            }
        }
    }

}
