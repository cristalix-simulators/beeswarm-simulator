package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EntityMonster;
import net.minecraft.server.v1_12_R1.GenericAttributes;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerEventListener {

    BeeSwarmWorldService beeSwarmWorldService;
    SchedulerService schedulerService;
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

        player.setGameMode(GameMode.ADVENTURE);

        var attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        attribute.setBaseValue(100);
        player.setHealth(100);

        player.addPotionEffect(new PotionEffect(
                PotionEffectType.REGENERATION,
                Integer.MAX_VALUE,
                0,
                false,
                false
        ));
    }

    @GenericEventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        event.setFoodLevel(20);
    }

    @GenericEventHandler
    public void onHangingBreakByEntity(HangingBreakByEntityEvent event) {
        event.setCancelled(true);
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
    @GenericEventHandler
    public void onPlayerDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            event.setCancelled(true);
            return;
        }

        var damager = event.getDamager();
        if (damager instanceof Player) {
            event.setCancelled(true);
            return;
        }

        var nmsDamager = ((CraftEntity) damager).getHandle();
        if (nmsDamager instanceof EntityMonster monster) {
            var originalDamage = monster.getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).getValue();
            var modifiers = event.modifiers;
            modifiers.put(EntityDamageEvent.DamageModifier.BASE, originalDamage);
            modifiers.put(EntityDamageEvent.DamageModifier.ARMOR, 0D);
        }

        handleDamageEvent(event);
    }

    @GenericEventHandler
    public void onPlayerDamageByBlock(EntityDamageByBlockEvent event) {
        handleDamageEvent(event);
    }

    @GenericEventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        handleDamageEvent(event);
    }

    private void handleDamageEvent(EntityDamageEvent event) {
        if (teleportIfVoid(event)) return;
        if (cancelIfDisabled(event)) return;
        respawnIfDead(event);
    }

    private boolean teleportIfVoid(EntityDamageEvent event) {
        var cancelled = event.getCause() == EntityDamageEvent.DamageCause.VOID;
        if (cancelled && event.getEntity() instanceof Player player) {
            event.setCancelled(true);
            schedulerService.runTaskLater(() ->
                    beeSwarmWorldService.teleportToSpawn(player, WorldName.START), 1);
            return true;
        } else {
            return false;
        }
    }

    private boolean cancelIfDisabled(EntityDamageEvent event) {
        var cancelled = !enabledDamageCauses.contains(event.getCause());
        event.setCancelled(cancelled);
        return cancelled;
    }

    private void respawnIfDead(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        var damage = event.getDamage();
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        damage -= damage * gamePlayer.getStatMap().getValue(StatName.DEFENSE);
        if (player.getHealth() - damage <= 2) {
            event.setCancelled(true);

            var maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            player.setHealth(maxHealth);
            beeSwarmWorldService.teleportToSpawn(player, WorldName.START);
        } else {
            event.setDamage(damage);
        }
    }

}
