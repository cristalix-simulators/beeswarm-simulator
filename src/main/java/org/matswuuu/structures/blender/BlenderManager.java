package org.matswuuu.structures.blender;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.CraftableItem;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;

@Manager
@Singleton
public class BlenderManager implements StructureManager {
    private final UserManager userManager;
    private final ItemManager itemManager;
    private final CraftableItemManager craftableItemManager;

    private final Map<User, BlenderItem> active = new HashMap<>();

    @Inject
    public BlenderManager(UserManager userManager, ItemManager itemManager, CraftableItemManager craftableItemManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.craftableItemManager = craftableItemManager;

        val structure = new Blender();

        ModTransfer.registerChannel("bss:press_blender", (p, data) -> press(p, structure));
        ModTransfer.registerChannel("bss:blender_new", this::craft);
        ModTransfer.registerChannel("bss:blender_stop", (p, data) -> stop(p));
        ModTransfer.registerChannel("bss:blender_end", (p, data) -> end(p));
        ModTransfer.registerChannel("bss:blender_speed", (p, data) -> speed(p));
    }


    @Override
    public void press(Player player, Structure structure) {
        val user = userManager.getUser(player);
        val outData = new ModTransfer();

        val values = craftableItemManager.getCraftableItems().values();
        for (val item : values) {
            val craftCost = item.getCost();

            outData.writeString(item.getName())
                    .writeString(item.getName());

            val description = String.format("§7 %s", item.getWordDescription());
            outData.writeString(description);

            val craftItems = new StringBuilder();
            val craftValues = new StringBuilder();

            for (val entry : craftCost.entrySet()) {
                craftItems.append(entry.getKey()).append(".");
                craftValues.append(entry.getValue()).append(".");
            }

            outData.writeString(craftItems.toString())
                    .writeString(craftValues.toString());

            var total = 0;
            for (val entry : craftCost.entrySet()) {
                val i = user.getItems().get(itemManager.getItem(entry.getKey()));
                if (i == null) {
                    total = 0;
                    break;
                }

                val max = i / entry.getValue();
                if ((total > max) || (total == 0)) total = max;
            }

            outData.writeInt(total);
        }

        outData.send("bss:blender_start", player);
    }

    public void craft(Player player, ModTransfer data) {
        val user = userManager.getUser(player);
        val item = (CraftableItem) itemManager.getItem(data.readString());
        val amount = data.readInt();

        val entries = item.getCost().entrySet();

        for (val e : entries) {
            val k = e.getKey();
            val v = e.getValue();

            userManager.removeItem(user, itemManager.getItem(k), v * amount);
        }
        active.put(user, new BlenderItem(item, amount));
    }

    public void stop(Player player) {
        val user = userManager.getUser(player);

        val blenderItem = active.get(user);
        val entries = blenderItem.getItem().getCost().entrySet();
        for (val e : entries) {
            val k = e.getKey();
            val v = e.getValue();

            userManager.addItem(user, itemManager.getItem(k), v * blenderItem.getAmount());
        }

        active.remove(user);
    }

    public void end(Player player) {
        val user = userManager.getUser(player);

        val blenderItem = active.get(user);
        userManager.addItem(user, blenderItem.getItem(), blenderItem.getAmount());

        active.remove(user);
    }

    public void speed(Player player) {
        val user = userManager.getUser(player);

        val blenderItem = active.get(user);
        val item = blenderItem.getItem();
        val amount = blenderItem.getAmount();
        val ticket = itemManager.getItem("ticket");

        userManager.addItem(user, item, amount);
        userManager.removeItem(user, ticket, amount);

        active.remove(user);
    }

    private void craftOpen(User user) {
        val blenderItem = active.get(user);
        val item = blenderItem.getItem();
        val amount = blenderItem.getAmount();
        val started = blenderItem.getStarted();

        val ticket = itemManager.getItem("ticket");
        val ticketsAmount = user.getItems().get(ticket);
        val tickets = ticketsAmount == null ? 0 : ticketsAmount;

        new ModTransfer()
                .writeString(item.getName())
                .writeString(item.getName())
                .writeInt(amount)
                .writeLong(started)
                .writeBoolean(tickets >= amount)
                .send("bss:blender_craft", user.getPlayer());
    }
}
