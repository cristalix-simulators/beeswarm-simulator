package org.matswuuu.mob.enemymob.event;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.events.mob.EventMobDefeatedEvent;
import org.matswuuu.events.mob.PlayerDefeatEnemyMobEvent;
import org.matswuuu.field.Field;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventMobManager {
    Map<UUID, EventMob> eventMobs = new HashMap<>();
    ItemManager itemManager;

    @Inject
    public EventMobManager(ItemManager itemManager) {
        this.itemManager = itemManager;

        ModTransfer.registerChannel("bss:event_rem_target", this::removeTargetLocation);
        ModTransfer.registerChannel("bss:event_damage", this::updateEventMobHealth);
    }

    public EventMob getMob(UUID uuid) {
        return eventMobs.get(uuid);
    }

    public void putMob(EventMob mob) {
        eventMobs.put(mob.getUuid(), mob);
    }

    public void spawnEventMob(EventMob mob, Collection<? extends Player> players) {
        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", mob.getName());
        val texture = ItemModifier
                .modifier(new ItemStack(Material.GOLD_BLOCK))
                .nbt(nbt)
                .get();

        val field = mob.getField();
        val mid = field.getMid();

        new ModTransfer()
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
                .send("bss:spawn_event_mob", players);
    }

    public void addTargetLocation(UUID uuid, Collection<? extends Player> players) {
        val mob = eventMobs.get(uuid);
        val targetLocation = mob.getField().getRandomFlowerBlock();
        mob.setTargetLocation(targetLocation);

        new ModTransfer()
                .writeUUID(uuid)
                .writeInt(targetLocation.getX())
                .writeInt(targetLocation.getY())
                .writeInt(targetLocation.getZ())
                .send("bss:event_add_target", players);
    }

    public void updateTargetLocation(UUID uuid, Player player) {
        val mob = eventMobs.get(uuid);
        val targetLocation = mob.getTargetLocation();

        new ModTransfer()
                .writeUUID(uuid)
                .writeInt(targetLocation.getX())
                .writeInt(targetLocation.getY())
                .writeInt(targetLocation.getZ())
                .send("bss:event_add_target", player);
    }

    private void removeTargetLocation(Player player, ModTransfer data) {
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

        val players = Bukkit.getOnlinePlayers();
        for (val p : players) {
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

    private void updateEventMobHealth(Player player, ModTransfer data) {
        val uuid = data.readUUID();
        val damage = data.readInt();

        val mob = eventMobs.get(uuid);
        mob.setHealth(mob.getHealth() - damage);

        checkMobHealth(mob);
    }

    public void removeEventMob(EventMob mob) {
        val uuid = mob.getUuid();
        eventMobs.remove(uuid);

        new ModTransfer()
                .writeUUID(uuid)
                .send("bss:remove_event_mob");
    }

    private void checkMobHealth(EventMob mob) {
        if (mob.getHealth() > 0) return;

        removeEventMob(mob);
        new EventMobDefeatedEvent(mob).callEvent();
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

    @RepeatingTask(period = 20)
    public class HealthUpdater extends BukkitRunnable {

        @Override
        public void run() {
            for (val e : eventMobs.entrySet())
                new ModTransfer()
                        .writeUUID(e.getKey())
                        .writeInt(e.getValue().getHealth())
                        .send("bss:event_health");
        }
    }
}
