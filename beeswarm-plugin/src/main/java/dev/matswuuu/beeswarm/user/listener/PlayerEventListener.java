package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EntityMonster;
import net.minecraft.server.v1_12_R1.GenericAttributes;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerEventListener {

    BeeSwarmWorldService beeSwarmWorldService;
    Set<EntityDamageEvent.DamageCause> enabledDamageCauses = EnumSet.of(
            EntityDamageEvent.DamageCause.FIRE,
            EntityDamageEvent.DamageCause.FIRE_TICK,
            EntityDamageEvent.DamageCause.ENTITY_ATTACK,
            EntityDamageEvent.DamageCause.CUSTOM
    );

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        player.getInventory().clear();

        var attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        attribute.setBaseValue(100);
        player.setHealth(100);
    }

    @GenericEventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        event.setFoodLevel(20);
    }

    @GenericEventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        event.setCancelled(event.getWhoClicked().getGameMode() != GameMode.CREATIVE);
    }

    @GenericEventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        event.setCancelled(event.getPlayer().getGameMode() != GameMode.CREATIVE);
    }

    @GenericEventHandler
    public void onPlayerSwapHandItemsEvent(PlayerSwapHandItemsEvent event) {
        event.setCancelled(event.getPlayer().getGameMode() != GameMode.CREATIVE);
    }

    @GenericEventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        event.setCancelled(event.getPlayer().getGameMode() != GameMode.CREATIVE);
    }

    @GenericEventHandler
    public void onPlayerPressBlock(PlayerInteractEvent event) {
        event.setCancelled(event.getPlayer().getGameMode() != GameMode.CREATIVE);
    }

    @GenericEventHandler
    public void onPlayerDamageByBlock(EntityDamageByBlockEvent event) {
        event.setCancelled(event.getEntity() instanceof Player);
    }

    @GenericEventHandler
    public void onPlayerArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        event.setCancelled(event.getPlayer().getGameMode() != GameMode.CREATIVE);
    }

    @GenericEventHandler
    public void onPlayerAttemptPickupItem(PlayerAttemptPickupItemEvent event) {
        var cancelled = event.getPlayer().getGameMode() != GameMode.CREATIVE;
        event.setFlyAtPlayer(false);
        event.setCancelled(cancelled);
    }

    @SuppressWarnings("deprecation")
    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDamageByEntity(EntityDamageByEntityEvent event) {
        var damager = event.getDamager();
        if (!(event.getEntity() instanceof Player)) {
            event.setCancelled(damager instanceof Player);
            return;
        }

        var nmsDamager = ((CraftEntity) damager).getHandle();
        if (nmsDamager instanceof EntityMonster monster) {
            var originalDamage = monster.getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).getValue();
            var modifiers = event.modifiers;
            modifiers.put(EntityDamageEvent.DamageModifier.BASE, originalDamage);
            modifiers.put(EntityDamageEvent.DamageModifier.ARMOR, 0D);
        }
    }

    @GenericEventHandler
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        var cause = event.getCause();
        if (cause == EntityDamageEvent.DamageCause.VOID) {
            event.setCancelled(true);
            beeSwarmWorldService.teleportToSpawn(player, "start");
            return;
        }

        if (!enabledDamageCauses.contains(cause)) {
            event.setCancelled(true);
            return;
        }

        var damage = event.getDamage();
        damage -= damage * UserUtil.getUser(player).getStats().get(Stats.DEFENSE);
        event.setDamage(damage);

        if (player.getHealth() - event.getFinalDamage() <= 2) {
            event.setCancelled(true);
            UserUtil.getUser(player).setPollen(0);

            var maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            player.setHealth(maxHealth);
            beeSwarmWorldService.teleportToSpawn(player, "start");
        }
    }

}
