package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SlotManager implements Listener {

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
            var yaw = Float.parseFloat(point.getTag()) + 180;
            var location = new Location(world, v3.getX(), v3.getY(), v3.getZ(), yaw, 0);
            location.getBlock().setType(Material.BARRIER);

            hiveBlocks.add(location);
        }
    }

    public void updateSlot(User user, int index) {
        var bee = user.getBees().get(index);
        var location = hiveBlocks.get(index);
        var name = bee == null ? "empty" : bee.getBeeType().getName();
        var texture = Utils.getTexturedItemStack(name + "_slot");

        ModTransferManager.get().send("bss:create-slot", user,
                "start",
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                texture
        );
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
