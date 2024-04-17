package org.matswuuu.mob.enemymob;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.matswuuu.BeeSwarm;
import org.matswuuu.events.mob.EnemyMobAttackPlayerEvent;
import org.matswuuu.events.mob.EnemyMobKillPlayerEvent;
import org.matswuuu.events.mob.PlayerDefeatEnemyMobEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.mob.AbstractMob;
import org.matswuuu.mob.enemymob.event.EventMobManager;
import org.matswuuu.mob.enemymob.fieldmob.FieldMob;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.util.*;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobManager implements Listener {
    WorldsManager worldsManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    EventMobManager eventMobManager;

    @Inject
    public EnemyMobManager(WorldsManager worldsManager, ItemManager itemManager,
                           FieldManager fieldManager, EventMobManager eventMobManager) {
        this.worldsManager = worldsManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.eventMobManager = eventMobManager;

        ModTransfer.registerChannel("bss:mobattack_player", this::mobAttackPlayer);
        ModTransfer.registerChannel("bss:defeat_mob", this::defeatMob);
    }

    private void mobAttackPlayer(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        val uuid = data.readUUID();
        val health = data.readInt();
        val mob = user.getMobs().getOrDefault(uuid, eventMobManager.getMob(uuid));

        mob.setHealth(health);

        user.damage(mob.getDamage());
        if (player.getHealth() < 2)
            new EnemyMobKillPlayerEvent(player, mob).callEvent();
        else
            new EnemyMobAttackPlayerEvent(player, mob).callEvent();
    }

    private void defeatMob(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        val uuid = data.readUUID();
        val mob = user.getMobs().get(uuid);

        new PlayerDefeatEnemyMobEvent(player, mob).callEvent();
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        val playerHealth = player.getHealth();
        val damage = event.getFinalDamage();
        if (playerHealth - damage <= 2) {
            event.setCancelled(true);

            User user = player.getBungeePlayer();
            user.setPollen(0);

            val world = Bukkit.getWorld("start");
            worldsManager.teleportToSpawn(player, world);

            player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        }
    }
}
