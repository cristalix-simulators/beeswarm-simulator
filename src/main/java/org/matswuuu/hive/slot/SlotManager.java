package org.matswuuu.hive.slot;

import lombok.val;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.BeeType;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.Egg;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.Worlds;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

public class SlotManager {
    private static final Map<UUID, Slot> slots = new HashMap<>();

    public static void createSlot(Player player, int index) {
        val world = Worlds.START.getWorld();
        val loc1 = new Location(world, -9, 101, 14);
        val loc2 = new Location(world, -13, 109, 14);

        val loc = Utils.getVolume(loc1, loc2).get(index);
        val uuid = UUID.randomUUID();
        val slot = new Slot(uuid, loc.getX(), loc.getY(), loc.getZ(), player.getUniqueId());

        slots.put(uuid, slot);
    }

    public static void showAll(Player player) {
        new ModTransfer().send("beeswarm:showAll", player);
    }

    public static void hideAll(Player player) {
        new ModTransfer().send("beeswarm:hideAll", player);
    }

    public static void openSlot(Player player, ModTransfer data) {
        val user = User.getUser(player);

        val slotUUID = data.readUUID();
        val bee = user.getBees().stream()
                .filter(b -> b.getUuid().equals(slotUUID))
                .findFirst()
                .orElse(null);

        if (bee == null) {
            val outData = new ModTransfer()
                    .writeUUID(slotUUID);

            user.getItems().forEach((item, amount) -> {
                if ((item instanceof Egg)) {
                    outData.writeString(((Enum<?>) item).name());
                    outData.writeString(item.getName());
                    outData.writeInt(amount);
                }
            });

            outData.send("beeswarm:empty_slot", player);
        } else {
            val outData = new ModTransfer()
                    .writeUUID(slotUUID)
                    .writeString(bee.getType().name())
                    .writeString(bee.getType().getName())
                    .writeInt(bee.getDamage())
                    .writeInt(bee.getGatherAmount())
                    .writeInt(bee.getProductionAmount())
                    .writeInt(bee.getLevel())
                    .writeDouble(bee.getBond())
                    .writeBoolean(bee.isGifted());

            user.getItems().forEach((item, amount) -> {
                if ((item instanceof Egg) || (item instanceof Treat)) {
                    outData.writeString(((Enum<?>) item).name());
                    outData.writeString(item.getName());
                    outData.writeInt(amount);
                }
            });

            outData.send("beeswarm:open_slot", player);
        }
    }

    public static void hiveItem(Player player, ModTransfer data) {
        val user = User.getUser(player);

        val slotUUID = data.readUUID();
        val bee = user.getBees().stream()
                .filter(b -> b.getUuid().equals(slotUUID))
                .findFirst()
                .orElse(null);

        val item  = Item.getItem(data.readString());
        val amount = data.readInt();

        if (item instanceof Treat) bee.feed((Treat) item, amount);
        else if (item instanceof Egg) {
            val type = ((Egg) item).hatch();

            if (bee == null) new Bee(slotUUID, user, type);
            else bee.update(type);
        }

        user.removeItem(item, amount);
    }
}
