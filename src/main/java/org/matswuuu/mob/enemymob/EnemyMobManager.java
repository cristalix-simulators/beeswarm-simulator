package org.matswuuu.mob.enemymob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.mob.EnemyMobAttackUserEvent;
import org.matswuuu.event.mob.EnemyMobKillUserEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.mob.enemymob.event.EventMob;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class EnemyMobManager implements InitializableManager {

    Map<UUID, EventMob> eventMobs = new HashMap<>();
    WorldsManager worldsManager;
    ItemManager itemManager;
    FieldManager fieldManager;

    @Override
    public void initialize() {
        UserModTransfer.registerPlayerChannel("bss:mobattack_player", this::mobAttackPlayer);
        UserModTransfer.registerUserChannel("bss:rem_target_mob", this::removeTargetMob);
    }

    public EventMob getEventMob(UUID uuid) {
        return eventMobs.get(uuid);
    }

    public void addEventMob(EventMob mob) {
        eventMobs.put(mob.getUuid(), mob);
    }

    public void removeEventMob(EventMob mob) {
        eventMobs.remove(mob.getUuid());
    }

    public void addTargetMob(User user, EnemyMob mob) {
        user.getTargetMobs().add(mob);
    }

    public void removeTargetMob(User user, EnemyMob mob) {
        user.getTargetMobs().remove(mob);
    }

    private void removeTargetMob(User user, UserModTransfer data) {
        val mobUuid = data.readUUID();
        val mob = user.getMobs().get(mobUuid);

        if (mob == null) {
            Utils.logCheater(user.getPlayer(), "remove target mob");
            return;
        }

        removeTargetMob(user, mob);
    }

    private void mobAttackPlayer(Player player, UserModTransfer data) {
        User user = player.getBungeePlayer();
        val uuid = data.readUUID();
        val mob = user.getMobs().getOrDefault(uuid, getEventMob(uuid));

        user.damage(mob.getDamage());
        if (player.getHealth() < 2)
            new EnemyMobKillUserEvent(user, mob).callEvent();
        else
            new EnemyMobAttackUserEvent(user, mob).callEvent();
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

            worldsManager.teleportToSpawn(player, "start");

            val maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            player.setHealth(maxHealth);
        }
    }

}
