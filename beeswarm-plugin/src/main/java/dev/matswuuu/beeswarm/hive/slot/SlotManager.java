package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.game.world.GameWorldService;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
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
public class SlotManager implements Listener, MessageListener {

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

    public AdvancedModTransfer getSlotData(Bee bee, int index) {
        var location = hiveBlocks.get(index);
        var name = bee == null ? "empty" : bee.getBeeType().getName();
        var texture = Utils.getTexturedItemStack(name + "_slot");

        return new AdvancedModTransfer()
                .writeString(world name)
                .writeDouble(location.getX())
                .writeDouble(location.getY())
                .writeDouble(location.getZ())
                .writeFloat(location.getYaw())
                .writeItem(texture);
    }

    public AdvancedModTransfer getSlotData(User user, int index) {
        var bees = user.getBees();
        return getSlotData(bees.size() <= index ? null : bees.get(index), index);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        var location = event.getClickedBlock().getLocation();
        System.out.println(location);
        var index = hiveBlocks.stream()
                .filter(l -> l.equals(location))
                .findFirst()
                .map(hiveBlocks::indexOf)
                .orElse(null);

        System.out.println(index);
        if (index == null) return;

        var player = event.getPlayer();
        var user = userDataService.getUser(player);

        slotMenuManager.openSlot(user, index);
    }

}
