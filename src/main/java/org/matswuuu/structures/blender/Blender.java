package org.matswuuu.structures.blender;

import lombok.val;
import lombok.var;
import org.bukkit.entity.Player;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.craftable.Craftable;
import org.matswuuu.structures.Structure;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;

import static org.matswuuu.item.ingredients.Other.TICKET;

public class Blender extends Structure {
    private static final Map<User, BlenderItem> active = new HashMap<>();

    public Blender() {
        super(5, 101, 5);
    }

    @Override
    public void press(User user) {
        if (active.containsKey(user)) craftOpen(user);
        else startOpen(user);
    }

    public static void craft(Player player, ModTransfer data) {
        val user = User.getUser(player);
        val item = (Craftable) Item.getItem(data.readString());
        val amount = data.readInt();

        item.getCraftCost().forEach((k, v) ->
                user.removeItem(k, v * amount));

        active.put(user, new BlenderItem(item, amount));
    }

    public static void stop(Player player, ModTransfer data) {
        val user = User.getUser(player);

        val blenderItem = active.get(user);
        blenderItem.getItem().getCraftCost().forEach((k, v) ->
                user.addItem(k, v * blenderItem.getAmount()));

        active.remove(user);
    }

    public static void end(Player player, ModTransfer data) {
        val user = User.getUser(player);

        val blenderItem = active.get(user);
        user.addItem(blenderItem.getItem(), blenderItem.getAmount());

        active.remove(user);
    }

    public static void speed(Player player, ModTransfer data) {
        val user = User.getUser(player);

        val blenderItem = active.get(user);
        user.addItem(blenderItem.getItem(), blenderItem.getAmount());
        user.removeItem(TICKET, blenderItem.getAmount());

        active.remove(user);
    }

    private static void startOpen(User user) {
        val outData = new ModTransfer();
        Craftable.items.forEach(item -> {
            val craftCost = item.getCraftCost();

            val name = item instanceof Enum<?> ? ((Enum<?>) item).name() : item.getLocalizedName();
            outData
                    .writeString(name)
                    .writeString(item.getName());

            val description = String.format("§7 %s", item.getDescription2());
            outData.writeString(description);

            val craftItems = new StringBuilder();
            val craftValues = new StringBuilder();

            for (val entry : craftCost.entrySet()) {
                craftItems.append(((Enum<?>) entry.getKey()).name()).append(".");
                craftValues.append(entry.getValue()).append(".");
            }

            outData
                    .writeString(craftItems.toString())
                    .writeString(craftValues.toString());

            var total = 0;
            for (val entry : craftCost.entrySet()) {
                val i = user.getItems().get(entry.getKey());
                if (i == null) {
                    total = 0;
                    break;
                }

                val max = i / entry.getValue();
                if ((total > max) || (total == 0)) total = max;
            }

            outData.writeInt(total);
        });

        outData.send("bss:blender_start", user.getPlayer());
    }

    private static void craftOpen(User user) {
        val blenderItem = active.get(user);
        val item = blenderItem.getItem();

        val ticket = user.getItems().get(TICKET);
        val tickets = ticket == null ? 0 : ticket;

        val name = item instanceof Enum<?> ? ((Enum<?>) item).name() : item.getLocalizedName();
        new ModTransfer()
                .writeString(name)
                .writeString(item.getName())
                .writeInt(blenderItem.getAmount())
                .writeLong(blenderItem.getStarted())
                .writeBoolean(tickets >= blenderItem.getAmount())
                .send("bss:blender_craft", user.getPlayer());
    }
}
