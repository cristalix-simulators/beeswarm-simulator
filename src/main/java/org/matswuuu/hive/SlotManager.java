package org.matswuuu.hive;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.utils.GsonUtility;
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
    ItemManager itemManager;
    BeeManager beeManager;
    EggManager eggManager;
    List<Location> hiveBlocks;

    @Inject
    public SlotManager(WorldsManager worldsManager, ItemManager itemManager,
                       BeeManager beeManager, EggManager eggManager) {
        this.itemManager = itemManager;
        this.beeManager = beeManager;
        this.eggManager = eggManager;

        val json = GsonUtility.readJsonObject("hive/slots.json");
        val pos1 = GsonUtility.getGson(json.get("pos1"), int[].class);
        val pos2 = GsonUtility.getGson(json.get("pos2"), int[].class);

        val world = worldsManager.getWorld("start").getWorld();
        val loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
        val loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);

        hiveBlocks = new ArrayList<>(Utils.getVolume(loc1, loc2));

        ModTransfer.registerChannel("bss:slot_item_use", this::useItem);
    }

    public void createSlot(Player player, Bee bee) {
        val loc = hiveBlocks.get(index);

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", STR."\{bee.getName()}_slot");
        val texture = ItemModifier
                .modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .get();

        new ModTransfer()
                .writeInt(index)
                .writeItem(texture)
                .writeInt(loc.getX())
                .writeInt(loc.getY())
                .writeInt(loc.getZ())
                .writeInt(0)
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
            bee.feed(treat, amount);
        else if (item instanceof Egg egg) {
            if (bee == null) eggManager.hatch(egg, user, slotUUID);
            else eggManager.hatch(egg, user, bee);
        }

        user.changeItemAmount(item, -amount);
    }

    @EventHandler
    public void onPlayerBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();

        for (int i = 0; i < 25; i++)
            createSlot(player, i);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        val block = event.getClickedBlock();
        val optional = hiveBlocks.stream()
                .filter(l -> l.getWorld().equals(block.getWorld()) &&
                        (l.getX() == block.getX()) &&
                        (l.getY() == block.getY()) &&
                        (l.getZ() == block.getZ()))
                .findFirst();

        if (optional.isEmpty()) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        val index = hiveBlocks.indexOf(optional.get());
        val bee = user.getBees().get(index);
    }
}
