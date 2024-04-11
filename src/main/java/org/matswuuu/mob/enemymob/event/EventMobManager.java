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
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.field.Field;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventMobManager {
    Map<UUID, EventMob> eventMobs = new HashMap<>();

    @Inject
    public EventMobManager() {
        ModTransfer.registerChannel("bss:event_rem_target", this::removeTargetLocation);
    }

    public EventMob getMob(UUID uuid) {
        return eventMobs.get(uuid);
    }

    public void spawnEventMob(EventMob mob, Field field) {
        val uuid = UUID.randomUUID();
        eventMobs.put(uuid, mob);

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", mob.getName());
        val texture = ItemModifier
                .modifier(new ItemStack(Material.GOLD_BLOCK))
                .nbt(nbt)
                .get();

        val mid = field.getMid();

        new ModTransfer()
                .writeUUID(uuid)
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
                .send("bss:spawn_eventmob");

        addTargetLocation(uuid);
    }

    private void addTargetLocation(UUID uuid) {
        val mob = eventMobs.get(uuid);
        val targetLocation = mob.getField().getRandomFlowerBlock();
        mob.setTargetLocation(targetLocation);

        new ModTransfer()
                .writeUUID(uuid)
                .writeInt(targetLocation.getX())
                .writeInt(targetLocation.getY())
                .writeInt(targetLocation.getZ())
                .send("bss:event_add_target");
    }

    private void updateTargetLocation(UUID uuid, Player player) {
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
            addTargetLocation(uuid);
        else
            updateTargetLocation(uuid, player);
    }

    public int countMobHealth() {
        var health = 2_000;

        val players = Bukkit.getOnlinePlayers();
        for (val p : players) {
            User user = p.getBungeePlayer();
            val bees = user.getBees().values();

            int total = 0;
            for (val b : bees)
                total += b.getLevel();

            health += total * bees.size();
        }

        return health;
    }
}
