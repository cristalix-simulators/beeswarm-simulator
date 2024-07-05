package org.matswuuu.hive.slot;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.game.world.GameWorldService;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.user.data.User;
import org.matswuuu.utils.Utils;

import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class SlotManager implements Listener, MessageListener {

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

            hiveBlocks.add(location);
        }
    }
//
//    public Bee createBee(User user, int index, JsonElement json) {
//        if (user.getBees().size() - 1 < index)
//            getSlotData(user, index).send("bss:create_slot", user);
//
//        return beeService.createBee(user, index, json);
//    }

    public AdvancedModTransfer getSlotData(User user, int index) {
        var bee = user.getBees().get(index);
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
