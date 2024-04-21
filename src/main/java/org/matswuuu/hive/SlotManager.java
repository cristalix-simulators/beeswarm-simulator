package org.matswuuu.hive;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.events.player.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class SlotManager implements Listener {
    List<Pair<Location, Integer>> hiveBlocks = new ArrayList<>();
    ItemManager itemManager;
    BeeManager beeManager;
    EggManager eggManager;

    @Inject
    public SlotManager(WorldsManager worldsManager, ItemManager itemManager,
                       BeeManager beeManager, EggManager eggManager) {
        this.itemManager = itemManager;
        this.beeManager = beeManager;
        this.eggManager = eggManager;

        val array = GsonUtility.getGsonArray("hive/slots.json");
        for (val j : array) {
            val obj = j.getAsJsonObject();
            val pos1 = GsonUtility.getGson(obj.get("pos1"), int[].class);
            val pos2 = GsonUtility.getGson(obj.get("pos2"), int[].class);
            val yaw = obj.get("yaw").getAsInt();

            val world = Bukkit.getWorld("start");
            val loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
            val loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);

            for (val l : Utils.getVolume(loc1, loc2))
                hiveBlocks.add(new Pair<>(l, yaw));
        }

        ModTransfer.registerChannel("bss:slot_item_use", this::useItem);
    }

    public ModTransfer getSlotData(Player player, int index) {
        User user = player.getBungeePlayer();
        val bee = user.getBees().get(index);
        val pair = hiveBlocks.get(index);
        val loc = pair.getFirst();
        val yaw = pair.getSecond();

        val name = bee == null ? "empty" : bee.getName();
        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", STR."\{name}_slot");
        val texture = ItemModifier
                .modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .get();

        return new ModTransfer()
                .writeItem(texture)
                .writeDouble(loc.getX() + 0.5)
                .writeDouble(loc.getY() - 0.5)
                .writeDouble(loc.getZ() + 0.5)
                .writeInt(yaw);
    }

    public void openSlot(Player player, int index) {
        User user = player.getBungeePlayer();
        val bees = user.getBees();
        if (bees.size() - 1 < index) return;
        val bee = bees.get(index);

        val outData = new ModTransfer().writeInt(index);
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
        val index = data.readInt();
        val name = data.readString();
        val amount = data.readInt();

        User user = player.getBungeePlayer();
        val bee = beeManager.getBee(player, index);
        val item = itemManager.getItem(name);

        if (item instanceof Treat treat)
            bee.feed(treat, amount);
        else if (item instanceof Egg egg) {
            if (bee == null) eggManager.hatch(egg, user, index);
            else eggManager.hatch(egg, user, index, bee);
        }

        user.changeItemAmount(item, -amount);
    }

    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();

        val outData = new ModTransfer();
        for (int i = 0; i < 25; i++) {
            val slotData = getSlotData(player, i);
            outData.getBuffer().writeBytes(slotData.getBuffer());
        }

        outData.send("bss:create_slots", player);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        val block = event.getClickedBlock();
        val optional = hiveBlocks.stream()
                .filter(pair -> {
                    val l = pair.getFirst();
                    return l.getWorld().equals(block.getWorld()) &&
                            (l.getX() == block.getX()) &&
                            (l.getY() == block.getY()) &&
                            (l.getZ() == block.getZ());
                })
                .findFirst();

        if (optional.isEmpty()) return;

        val player = event.getPlayer();
        val index = hiveBlocks.indexOf(optional.get());

        openSlot(player, index);
    }
}
