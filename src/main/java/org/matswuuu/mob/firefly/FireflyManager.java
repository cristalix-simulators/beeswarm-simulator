package org.matswuuu.mob.firefly;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.events.DayTimeChangeEvent;
import org.matswuuu.events.mob.PlayerIntersectsEntityBBEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FireflyManager implements Listener {
    Set<UUID> fireflies = new HashSet<>();
    ItemManager itemManager;
    FieldManager fieldManager;
    int amount;
    String[] fields;
    Map<String, Integer> itemReward;

    @NonFinal
    Field currentField;

    @Inject
    public FireflyManager(ItemManager itemManager, FieldManager fieldManager) {
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;

        val jsonObject = GsonUtility.readJsonObject("challenge/firefly.json");
        amount = jsonObject.get("amount").getAsInt();
        fields = GsonUtility.getGson(jsonObject.get("fields"), String[].class);
        itemReward = GsonUtility.getItemMap(jsonObject.get("itemReward"));
    }

    @EventHandler
    public void onDayTimeChangeEvent(DayTimeChangeEvent event) {
        if (event.isDay()) {
            fireflies.clear();
            new ModTransfer().send("bss:remove_fireflies");

            return;
        }

        val random = new Random();
        currentField = fieldManager.getField(
                fields[random.nextInt(fields.length)]);

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", "firefly");
        val texture = ItemModifier
                .modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .get();

        val outData = new ModTransfer()
                .writeString(currentField.getWorld())
                .writeItem(texture);

        for (int i = 0; i < amount; i++) {
            val uuid = UUID.randomUUID();
            fireflies.add(uuid);

            val block = currentField.getRandomFlowerBlock().getBlock();
            outData.writeUUID(uuid)
                    .writeInt(block.getX())
                    .writeInt(block.getY())
                    .writeInt(block.getZ());
        }

        outData.send("bss:spawn_fireflies");
    }

    @EventHandler
    public void onPlayerIntersectEntityBB(PlayerIntersectsEntityBBEvent event) {
        val uuid = event.getMobUuid();
        if (!fireflies.contains(uuid)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val random = new Random();
        val itemEntry = new ArrayList<>(itemReward.entrySet()).get(random.nextInt(itemReward.size()));
        user.changeItemAmount(itemManager.getItem(itemEntry.getKey()), itemEntry.getValue());

        val mid = currentField.getMid().getBlock();
        val radius = (int) Math.sqrt(currentField.getArea().size());
        val blocks = Utils.getRelativeBlocks(mid, radius, 1);

        val outData = new ModTransfer().writeUUID(uuid);
        for (val b : blocks)
            outData.writeInt(b.getX())
                    .writeInt(b.getY())
                    .writeInt(b.getZ());

        val block = currentField.getRandomFlowerBlock().getBlock();
        outData.writeInt(block.getX())
                .writeInt(block.getY())
                .writeInt(block.getZ())
                .send("bss:move_firefly", player);
    }
}
