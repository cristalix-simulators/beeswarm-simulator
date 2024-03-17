package org.matswuuu.hive.slot;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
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
public class SlotManager {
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

        val world = worldsManager.getLocationWorld("start").getWorld();
        val loc1 = new Location(world, -9, 101, 14);
        val loc2 = new Location(world, -13, 109, 14);

        hiveBlocks = new ArrayList<>(Utils.getVolume(loc1, loc2));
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

    public void showAll(Player player) {
        new ModTransfer().send("bss:show_all", player);
    }

    public void hideAll(Player player) {
        new ModTransfer().send("bss:hide_all", player);
    }

    public void openSlot(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        val userItems = user.getItems();
        val slotUUID = data.readUUID();
        val bee = beeManager.getBee(player, slotUUID);

        val outData = new ModTransfer().writeUUID(slotUUID);

        if (bee == null) {
            val eggs = itemManager.getItems(Egg.class);
            for (val egg : eggs)
                outData.writeString(egg.getName())
                        .writeString(egg.getLocalizedName())
                        .writeInt(userItems.get(egg));

            outData.send("bss:empty_slot_open", player);
        } else {
            outData.writeString(bee.getName())
                    .writeString(bee.getLocalizedName())
                    .writeInt(bee.getDamage())
                    .writeInt(bee.getGatherAmount())
                    .writeInt(bee.getProductionAmount())
                    .writeInt(bee.getLevel())
                    .writeDouble(bee.getBond())
                    .writeBoolean(bee.isGifted());

            val items = itemManager.getItems(Egg.class, Treat.class);
            for (val i : items)
                outData.writeString(i.getName())
                        .writeString(i.getLocalizedName())
                        .writeInt(userItems.get(i));

            outData.send("bss:open_slot", player);
        }
    }

    public void useItem(Player player, ModTransfer data) {
        val slotUUID = data.readUUID();
        val texture = data.readString();
        val amount = data.readInt();

        User user = player.getBungeePlayer();
        val bee = beeManager.getBee(player, slotUUID);
        val item  = itemManager.getItem(texture);

        if (item instanceof Treat treat)
            beeManager.feed(bee, treat, amount);
        else if (item instanceof Egg egg) {
            if (bee == null) eggManager.hatch(egg, user, slotUUID);
            else eggManager.hatch(egg, user, bee);
        }

        userManager.removeItem(user, item, amount);
    }
}
