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
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.base.jelly.Jelly;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.item.ItemModifier;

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

        UserModTransfer.registerUserChannel("bss:slot_item_use", this::useItem);
    }

    public UserModTransfer getSlotData(User user, int index) {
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

        return new UserModTransfer()
                .writeItem(texture)
                .writeDouble(loc.getX() + 0.5)
                .writeDouble(loc.getY() - 0.5)
                .writeDouble(loc.getZ() + 0.5)
                .writeInt(yaw);
    }

    public void openSlot(User user, int index) {
        val bees = user.getBees();
        if (bees.size() - 1 < index) return;
        val bee = bees.get(index);

        val outData = new UserModTransfer().writeInt(index);
        if (bee == null)
            outData.send("bss:open_empty_slot", user);
        else
            outData.writeString(bee.getRarity().toString())
                    .writeString(bee.getName())
                    .writeString(bee.getLocalizedName())
                    .writeInt(bee.getDamage())
                    .writeInt(bee.getGatherAmount())
                    .writeInt(bee.getProductionAmount())
                    .writeInt(bee.getLevel())
                    .writeLong(bee.getBond())
                    .writeLong(beeManager.getLEVEL_BOND().higherKey(bee.getBond()))
                    .writeBoolean(bee.isGifted())
                    .send("bss:open_slot", user);
    }

    public void useItem(User user, UserModTransfer data) {
        val index = data.readInt();
        val name = data.readString();
        var amount = data.readInt();

        val item = itemManager.getItem(name);

        val userItems = user.getItems();
        if (!userItems.containsKey(item) || (userItems.get(item) <= amount)) {
            Utils.logCheater(user.getPlayer(), "hive slot use item");
            return;
        }

        val bee = beeManager.getBee(user, index);

        if (item instanceof Treat treat) {
            beeManager.feed(bee, treat, amount);
        } else if (item instanceof Egg egg) {
            if (bee == null) eggManager.hatch(egg, user, index);
            else eggManager.transform(egg, user, index, bee);
        } else if (item instanceof Jelly jelly) {
            val requireRarity = data.readBoolean();
            val rarityRequired = switch (data.readInt()) {
                case 0 -> Bee.Rarity.RARE;
                case 1 -> Bee.Rarity.EPIC;
                case 2 -> Bee.Rarity.LEGENDARY;
                default -> throw new IllegalStateException("Unexpected value: " + data.readInt());
            };
            val requireGiftedness = data.readBoolean();

            for (int i = 1; i <= amount; i++) {
                if (randomBee(jelly, requireGiftedness, requireRarity, rarityRequired, user, index, bee)) {
                    amount = i;

                    user.getPlayer().sendMessage(String.valueOf(i));
                    break;
                }

                if (i == amount) {
                    val gifted = Math.random() <= jelly.getGiftedChance();
                    eggManager.transform(Bee.Rarity.RARE, user, index, bee, gifted);
                }
            }
        }

        user.changeItemAmount(item, -amount);
    }

    private boolean randomBee(Jelly jelly, boolean requireGiftedness, boolean requireRarity,
                              Bee.Rarity rarityRequired, User user, int index, Bee bee) {
        val chances = jelly.getChances();
        val random = new Random().nextInt(100);
        for (val e : chances.entrySet()) {
            val pair = e.getValue();

            if ((pair.getFirst() <= random) && (random <= pair.getSecond())) {
                val rarity = e.getKey();
                val gifted = Math.random() <= jelly.getGiftedChance();

                if (!gifted && requireGiftedness) continue;
                if (requireRarity && (rarity != rarityRequired)) continue;

                eggManager.transform(rarity, user, index, bee, gifted);
                return true;
            }
        }

        return false;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val outData = new UserModTransfer();
        for (int i = 0; i < 25; i++) {
            val slotData = getSlotData(user, i);
            outData.getBuffer().writeBytes(slotData.getBuffer());
        }

        outData.send("bss:create_slots", user);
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
        User user = player.getBungeePlayer();
        val index = hiveBlocks.indexOf(optional.get());

        openSlot(user, index);
    }

}
