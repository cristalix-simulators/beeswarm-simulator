package org.matswuuu.hive.slot;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.item.ingredients.Egg;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.Utils;
import org.matswuuu.structures.Worlds;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class SlotManager {
    private static final World world = Worlds.START.getWorld();
    private static final Location loc1 = new Location(world, -9, 101, 14);
    private static final Location loc2 = new Location(world, -13, 109, 14);

    private final UserManager userManager;
    private final BeeManager beeManager;
    private final ItemManager itemManager;
    private final Map<UUID, Slot> slots = new HashMap<>();

    public void createSlot(Player player, int index) {
        val loc = Utils.getVolume(loc1, loc2).get(index);
        val uuid = UUID.randomUUID();
        val slot = new Slot(uuid, loc.getX(), loc.getY(), loc.getZ());

        new ModTransfer()
                .writeUUID(uuid)
                .writeDouble(loc.getX())
                .writeDouble(loc.getY())
                .writeDouble(loc.getZ())
                .send("bss:create_slot", player);

        slots.put(uuid, slot);
    }

    public void showAll(Player player) {
        new ModTransfer().send("bss:show_all", player);
    }

    public void hideAll(Player player) {
        new ModTransfer().send("bss:hide_all", player);
    }

    public void openSlot(Player player, ModTransfer data) {
        val user = userManager.getUser(player);
        val slotUUID = data.readUUID();
        val bee = beeManager.getBee(player, slotUUID);

        val outData = new ModTransfer().writeUUID(slotUUID);

        if (bee == null) {
            user.getItems().forEach((item, amount) -> {
                if ((item instanceof Egg)) {
                    outData.writeString(item.getTexture())
                            .writeString(item.getName())
                            .writeInt(amount);
                }
            });

            outData.send("bss:empty_slot_open", player);
        } else {
            outData.writeString(bee.getType().name())
                    .writeString(bee.getType().getName())
                    .writeInt(bee.getDamage())
                    .writeInt(bee.getGatherAmount())
                    .writeInt(bee.getProductionAmount())
                    .writeInt(bee.getLevel())
                    .writeDouble(bee.getBond())
                    .writeBoolean(bee.isGifted());

            user.getItems().forEach((item, amount) -> {
                if ((item instanceof Egg) || (item instanceof Treat)) {
                    outData.writeString(item.getTexture())
                            .writeString(item.getName())
                            .writeInt(amount);
                }
            });

            outData.send("bss:open_slot", player);
        }
    }

    public void useItem(Player player, ModTransfer data) {
        val slotUUID = data.readUUID();
        val texture = data.readString();
        val amount = data.readInt();

        val user = userManager.getUser(player);
        val bee = beeManager.getBee(player, slotUUID);
        val item  = itemManager.getItem(texture);

        if (item instanceof Treat) bee.feed((Treat) item, amount);
        else if (item instanceof Egg) {
            val type = ((Egg) item).hatch();

            if (bee == null) beeManager.createBee();
            else bee.update(type);
        }

        userManager.removeItem(user, item, amount);
    }
}
