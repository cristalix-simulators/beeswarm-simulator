package org.matswuuu.hive.slot;

import org.bukkit.entity.Player;
import org.matswuuu.bee.Bee;
import org.matswuuu.item.ingredients.Egg;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

public class SlotManager {
    private static final Map<UUID, Slot> slots = new HashMap<>();

    public static void registerChannels() {
        ModTransfer.registerChannel("beeswarm:click_slot", SlotManager::openSlot);
    }

    public static void createSlot(double x, double y, double z, Player player) {
        UUID uuid = UUID.randomUUID();
        Slot slot = new Slot(uuid, x, y, z, player.getUniqueId());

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

        ModTransfer outData = new ModTransfer();
        outData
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
            }
        });

        outData.send("beeswarm:open_slot", player);
    }
}
