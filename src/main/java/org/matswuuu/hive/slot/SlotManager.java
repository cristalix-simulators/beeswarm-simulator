package org.matswuuu.hive.slot;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.matswuuu.bee.Bee;
import org.matswuuu.bee.BeeType;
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

    public static void registerChannels() {
        ModTransfer.registerChannel("beeswarm:click_slot", SlotManager::openSlot);
        ModTransfer.registerChannel("beeswarm:hive_item", SlotManager::hiveItem);
    }

    public static void createSlot(Player player, int index) {
        World world = Worlds.START.getWorld();
        Location loc1 = new Location(world, -9, 101, 14);
        Location loc2 = new Location(world, -13, 109, 14);

        Location loc = Utils.getVolume(loc1, loc2).get(index);
        UUID uuid = UUID.randomUUID();
        Slot slot = new Slot(uuid, loc.getX(), loc.getY(), loc.getZ(), player.getUniqueId());

        slots.put(uuid, slot);
    }

    public static void showAll() {
        new ModTransfer().send("beeswarm:showAll");
    }

    public static void hideAll() {
        new ModTransfer().send("beeswarm:hideAll");
    }

    private static void openSlot(Player player, ModTransfer data) {
        User user = User.getUser(player);

        UUID slotUUID = data.readUUID();
        Bee bee = user.getBees().stream()
                .filter(b -> b.getUuid().equals(slotUUID))
                .findFirst()
                .orElse(null);

        if (bee == null) {
            ModTransfer outData = new ModTransfer()
                    .writeUUID(slotUUID);

            user.getItems().forEach((item, amount) -> {
                if ((item instanceof Egg)) {
                    outData.writeString(((Enum<?>) item).name());
                    outData.writeDouble((double) amount);
                }
            });

            outData.send("beeswarm:empty_slot", player);
        } else {
            ModTransfer outData = new ModTransfer()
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
                    outData.writeDouble((double) amount);
                }
            });

            outData.send("beeswarm:open_slot", player);
        }
    }

    private static void hiveItem(Player player, ModTransfer data) {
        User user = User.getUser(player);

        UUID slotUUID = data.readUUID();
        Bee bee = user.getBees().stream()
                .filter(b -> b.getUuid().equals(slotUUID))
                .findFirst()
                .orElse(null);

        Item item  = Item.getItem(data.readString());
        int amount = data.readInt();

        if (item instanceof Treat) bee.feed((Treat) item, amount);
        else if (item instanceof Egg) {
            BeeType type = ((Egg) item).hatch();

            if (bee == null) new Bee(slotUUID, user, type);
            else bee.update(type);
        };


        user.removeItem(item, amount);
    }
}
