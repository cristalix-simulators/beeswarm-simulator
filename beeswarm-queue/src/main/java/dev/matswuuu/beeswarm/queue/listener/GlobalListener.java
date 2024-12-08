package dev.matswuuu.beeswarm.queue.listener;

import dev.matswuuu.sprukkit.library.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import net.minecraft.server.v1_12_R1.PacketPlayOutNamedSoundEffect;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.event.AsyncPlayerChatEvent;

@Component
public class GlobalListener {

    @GenericEventHandler
    private void onWeatherChangeEvent(WeatherChangeEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onInventoryOpenEvent(InventoryOpenEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onVehicleExitEvent(VehicleExitEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onSendChat(AsyncPlayerChatEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onBlockDamage(BlockDamageEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onBlock(BlockPlaceEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onDamage(EntityDamageEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onDamage(EntityDamageByEntityEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onBreakBlock(BlockBreakEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onFoodLevelChangeEvent(FoodLevelChangeEvent event) {
        event.setFoodLevel(20);
    }

    @GenericEventHandler
    private void inventoryDragEvent(InventoryDragEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void playerDropItemEvent(PlayerDropItemEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void entityPickupItemEvent(EntityPickupItemEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void playerSwapHandItemsEvent(PlayerSwapHandItemsEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onCraftItemEvent(CraftItemEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void entityCombust(EntityCombustEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void inventoryOpenEvent(InventoryOpenEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    private void onPlayerArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onPlayerPacketSend(AsyncGamePlayerSendPacketEvent<PacketPlayOutNamedSoundEffect> event) {
        event.setCancelled(true);
    }

}
