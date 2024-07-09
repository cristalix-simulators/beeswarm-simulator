package org.matswuuu.hive.slot;

import com.google.inject.Inject;
import dev.matswuuu.game.world.GameWorldService;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.user.data.User;
import org.matswuuu.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SlotService implements Listener, MessageListener {

    List<Location> hiveBlocks = new ArrayList<>();
    UserDataService userDataService;
    GameWorldService gameWorldService;
    SlotMenuManager slotMenuManager;

    @PostConstruct
    public void init() {
        var startWorld = gameWorldService.getGameWorld("start");
        var world = startWorld.getWorld();
        var slotsPoints = gameWorldService.getPoints(startWorld, "hiveslot");

        for (var point : slotsPoints) {
            var v3 = point.getV3();
            var yaw = Float.parseFloat(point.getTag());
            var location = new Location(world, v3.getX(), v3.getY(), v3.getZ(), yaw, 0);
            location.getBlock().setType(Material.BARRIER);

            hiveBlocks.add(location);
        }
    }

    public AdvancedModTransfer getSlotData(Bee bee, int index) {
        var location = hiveBlocks.get(index);
        var name = bee == null ? "empty" : bee.getBeeType().getName();
        var texture = Utils.getTexturedItemStack(name + "_slot");

        return new AdvancedModTransfer()
                .writeItem(texture)
                .writeDouble(location.getX() + 0.5)
                .writeDouble(location.getY() - 0.5)
                .writeDouble(location.getZ() + 0.5)
                .writeFloat(location.getYaw());
    }

    public AdvancedModTransfer getSlotData(User user, int index) {
        var bees = user.getBees();
        return getSlotData(bees.size() <= index ? null : bees.get(index), index);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var user = userDataService.getUser(event.getPlayer());

        var outData = new AdvancedModTransfer();
        for (int i = 0; i < 25; i++) {
            var slotData = getSlotData(user, i);
            outData.writeData(slotData);
        }

        outData.send("bss:create_slots", user);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        var location = event.getClickedBlock().getLocation();
        var index = hiveBlocks.stream()
                .filter(l -> l.equals(location))
                .findFirst()
                .map(hiveBlocks::indexOf)
                .orElse(null);

        if (index == null) return;

        var player = event.getPlayer();
        var user = userDataService.getUser(player);

        slotMenuManager.openSlot(user, index);
    }

}
