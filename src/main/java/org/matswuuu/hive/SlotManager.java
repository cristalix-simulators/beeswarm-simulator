package org.matswuuu.hive;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.field.Field;
import org.matswuuu.guide.GuideManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.base.egg.CertainEgg;
import org.matswuuu.item.base.egg.CertainEggManager;
import org.matswuuu.item.base.jelly.Jelly;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.UserManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.item.ItemModifier;

import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class SlotManager implements InitializableManager {

    List<Pair<Location, Integer>> hiveBlocks = new ArrayList<>();
    WorldManager worldManager;
    UserRepository userRepository;
    UserManager userManager;
    ItemManager itemManager;
    BeeManager beeManager;
    EggManager eggManager;
    CertainEggManager certainEggManager;
    GuideManager guideManager;

    @Override
    public void initialize() {
        for (val j : GsonUtility.getGsonArray("hive/slots.json")) {
            val obj = j.getAsJsonObject();
            val pos1 = GsonUtility.getGson(obj.get("pos1"), int[].class);
            val pos2 = GsonUtility.getGson(obj.get("pos2"), int[].class);
            val yaw = obj.get("yaw").getAsInt();

            val world = worldManager.getWorldData("start").getWorld();
            val loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
            val loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);

            for (val l : Utils.getVolume(loc1, loc2))
                hiveBlocks.add(new Pair<>(l, yaw));
        }

        AdvancedModTransfer.registerUserChannel("bss:slot_item_use", this::useItem);
    }

    public Bee createBee(User user, int index, JsonElement json) {
        if (user.getBees().size() - 1 < index)
            getSlotData(user, index).send("bss:create_slot", user);

        return beeManager.createBee(user, index, json);
    }

    public AdvancedModTransfer getSlotData(User user, int index) {
        val bee = user.getBees().get(index);
        val pair = hiveBlocks.get(index);
        val loc = pair.getFirst();
        val yaw = pair.getSecond();
        val name = bee == null ? "empty" : bee.getName();
        val texture = Utils.getTexturedItemStack(STR."\{name}_slot");

        return new AdvancedModTransfer()
                .writeItem(texture)
                .writeDouble(loc.getX() + 0.5)
                .writeDouble(loc.getY() - 0.5)
                .writeDouble(loc.getZ() + 0.5)
                .writeInt(yaw);
    }

    private void openSlot(User user, int index) {
        val bees = user.getBees();
        if (bees.size() - 1 < index) return;
        val bee = bees.get(index);

        val outData = new AdvancedModTransfer().writeInt(index);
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
                    .writeLong(beeManager.getBondPerLevel().higherKey(bee.getBond()))
                    .writeBoolean(bee.isGifted())
                    .send("bss:open_slot", user);
    }

    public void useItem(User user, AdvancedModTransfer data) {
        val index = data.readInt();
        val itemName = data.readString();
        var amount = data.readInt();

        val item = itemManager.getItem(itemName);
        val bee = user.getBees().get(index);

        guideManager.sendNextPath(user.getPlayer(), 1);

        if (item instanceof Treat treat) {
            beeManager.feed(user, bee, treat, amount);
            userManager.complete(user, Quest.Requirement.FEED_TREAT_TO_BEE,
                    Map.of(itemName, (double) amount));
        } else if (item instanceof Egg egg) {
            if (bee == null) eggManager.hatch(egg, user, index);
            else eggManager.transform(egg, user, index, bee);
        } else if (item instanceof CertainEgg egg) {
            if (bee == null) certainEggManager.hatch(egg, user, index);
            else certainEggManager.transform(egg, user, index, bee);
        } else if (item instanceof Jelly jelly) {
            userManager.complete(user, Quest.Requirement.FEED_TREAT_TO_BEE,
                    Map.of(itemName, (double) amount));

            val requireRarity = data.readBoolean();
            val rarityRequired = switch (data.readInt()) {
                case 0 -> Bee.Rarity.RARE;
                case 1 -> Bee.Rarity.EPIC;
                case 2 -> Bee.Rarity.LEGENDARY;
                default -> throw new IllegalStateException("Unexpected value: " + data.readInt());
            };
            val requireGiftedness = data.readBoolean();

            forAmount: for (int i = 1; i <= amount; i++) {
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
                        break forAmount;
                    }
                }

                if (i == amount) {
                    val gifted = Math.random() <= jelly.getGiftedChance();
                    eggManager.transform(Bee.Rarity.RARE, user, index, bee, gifted);
                }
            }
        }

        userRepository.changeItemAmount(user, item, -amount);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onUserJoin(UserJoinEvent event) {
        val user = event.getUser();

        val outData = new AdvancedModTransfer();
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
