package org.matswuuu.mob.enemymob.event;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.mob.EventMobDefeatedEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventMobManager implements Listener {

    Map<UUID, EventMob> eventMobs = new HashMap<>();
    ItemManager itemManager;
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;

    @Inject
    public EventMobManager(ItemManager itemManager, FieldManager fieldManager,
                           EnemyMobManager enemyMobManager) {
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.enemyMobManager = enemyMobManager;

        UserModTransfer.registerPlayerChannel("bss:event_rem_target", this::removeTargetLocation);
    }

    public EventMob getMob(UUID uuid) {
        return eventMobs.get(uuid);
    }

    public void add(EventMob mob) {
        eventMobs.put(mob.getUuid(), mob);
    }

    public void spawnEventMob(EventMob mob, Collection<? extends Player> players) {
        val texture = Utils.getTexturedItemStack(mob.getName());
        val field = mob.getField();
        val mid = field.getMid();

        new UserModTransfer()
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
        val mob = eventMobs.get(uuid);
        val targetLocation = mob.getField().getRandomFlowerBlock();
        mob.setTargetLocation(targetLocation);

        new UserModTransfer()
                .writeUUID(uuid)
                .writeInt(targetLocation.getX())
                .writeInt(targetLocation.getY())
                .writeInt(targetLocation.getZ())
                .sendToPlayers("bss:event_add_target", players);
    }

    public void updateTargetLocation(UUID uuid, Player player) {
        val mob = eventMobs.get(uuid);
        val targetLocation = mob.getTargetLocation();

        new UserModTransfer()
                .writeUUID(uuid)
                .writeInt(targetLocation.getX())
                .writeInt(targetLocation.getY())
                .writeInt(targetLocation.getZ())
                .send("bss:event_add_target", player);
    }

    private void removeTargetLocation(Player player, UserModTransfer data) {
        val uuid = data.readUUID();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        val mob = eventMobs.get(uuid);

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
        eventMobs.remove(uuid);

        new UserModTransfer()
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
                    user.addBattlePoints(500);
                    user.changeItemAmount(itemManager.getItem(e1.getKey()), entry.getValue() + giftedBonus);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        for (val mob : eventMobs.values())
            updateTargetLocation(mob.getUuid(), player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        for (val mob : eventMobs.values())
            enemyMobManager.removeTargetMob(user, mob);
    }

    @RepeatingTask(period = 20)
    public class Updater extends BukkitRunnable {

        @Override
        public void run() {

            for (val e : new HashSet<>(eventMobs.entrySet())) {
                val mob = e.getValue();
                new UserModTransfer()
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
