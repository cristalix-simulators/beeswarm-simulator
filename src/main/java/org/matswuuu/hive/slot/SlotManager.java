package org.matswuuu.hive.slot;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SlotManager implements Listener {
    World world;
    UserManager userManager;
    WorldsManager worldsManager;
    ItemManager itemManager;
    BeeManager beeManager;
    EggManager eggManager;
    List<Location> hiveBlocks;

    @Inject
    public SlotManager(UserManager userManager, WorldsManager worldsManager,
                       ItemManager itemManager, BeeManager beeManager,
                       EggManager eggManager) {
        this.userManager = userManager;
        this.worldsManager = worldsManager;
        this.itemManager = itemManager;
        this.beeManager = beeManager;
        this.eggManager = eggManager;

        world = worldsManager.getLocationWorld("start").getWorld();
        val loc1 = new Location(world, -9, 101, 14);
        val loc2 = new Location(world, -13, 109, 14);

        hiveBlocks = new ArrayList<>(Utils.getVolume(loc1, loc2));

        ModTransfer.registerChannel("bss:slot_click", (p, data) ->
                openSlot(p, data.readUUID()));
        ModTransfer.registerChannel("bss:slot_item_use", this::useItem);
    }

    public void createSlot(Player player, int index) {
        val loc = hiveBlocks.get(index);

        new ModTransfer()
                .writeUUID(UUID.randomUUID())
                .writeDouble(loc.getX())
                .writeDouble(loc.getY())
                .writeDouble(loc.getZ())
                .send("bss:create_slot", player);
    }

    public void openSlot(Player player, UUID slotUUID) {
        val bee = beeManager.getBee(player, slotUUID);
        val outData = new ModTransfer().writeUUID(slotUUID);

        if (bee == null)
            outData.send("bss:open_empty_slot", player);
        else
            outData.writeString(bee.getName())
                    .writeInt(bee.getDamage())
                    .writeInt(bee.getGatherAmount())
                    .writeInt(bee.getProductionAmount())
                    .writeInt(bee.getLevel())
                    .writeLong(bee.getBond())
                    .writeBoolean(bee.isGifted())
                    .send("bss:open_slot", player);
    }

    public void useItem(Player player, ModTransfer data) {
        val slotUUID = data.readUUID();
        val name = data.readString();
        val amount = data.readInt();

        User user = player.getBungeePlayer();
        val bee = beeManager.getBee(player, slotUUID);
        val item = itemManager.getItem(name);

        if (item instanceof Treat treat)
            beeManager.feed(bee, treat, amount);
        else if (item instanceof Egg egg) {
            if (bee == null) eggManager.hatch(egg, user, slotUUID);
            else eggManager.hatch(egg, user, bee);
        }

        userManager.removeItem(user, item, amount);
    }

    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();

        for (int i = 0; i < 25; i++)
            createSlot(player, i);
    }


    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        val playerWorld = player.getWorld();

        new ModTransfer()
                .writeBoolean(playerWorld.equals(world))
                .send("bss:slot_control", player);
    }
}
