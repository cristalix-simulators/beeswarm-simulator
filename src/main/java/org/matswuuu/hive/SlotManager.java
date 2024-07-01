package org.matswuuu.hive;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.guide.GuideService;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.base.egg.CertainEgg;
import org.matswuuu.item.base.egg.CertainEggService;
import org.matswuuu.item.base.jelly.Jelly;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.user.test.UserDataService;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.UserService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.item.ItemService;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.base.egg.EggService;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.user.data.User;
import org.matswuuu.utils.Utils;

import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class SlotManager implements MessageListener, InitializableManager {

    List<Pair<Location, Integer>> hiveBlocks = new ArrayList<>();
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    UserDataService userDataService;
    UserService userService;
    ItemService itemService;
    BeeService beeService;
    EggService eggService;
    CertainEggService certainEggService;
    GuideService guideService;
    TreeMap<Long, Integer> bondPerLevel;

    @Override
    public void initialize() {
        for (val j : GsonUtility.getGsonArray("hive/slots.json")) {
            val obj = j.getAsJsonObject();
            val pos1 = GsonUtility.getGson(obj.get("pos1"), int[].class);
            val pos2 = GsonUtility.getGson(obj.get("pos2"), int[].class);
            val yaw = obj.get("yaw").getAsInt();

//            val world = beeSwarmWorldService.getWorldData("start").getWorld();
//            val loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
//            val loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);
//
//            for (val l : Utils.getVolume(loc1, loc2))
//                hiveBlocks.add(new Pair<>(l, yaw));
        }

    }
//
//    public Bee createBee(User user, int index, JsonElement json) {
//        if (user.getBees().size() - 1 < index)
//            getSlotData(user, index).send("bss:create_slot", user);
//
//        return beeService.createBee(user, index, json);
//    }

    public AdvancedModTransfer getSlotData(User user, int index) {
        val bee = user.getBees().get(index);
        val pair = hiveBlocks.get(index);
        val loc = pair.getFirst();
        val yaw = pair.getSecond();
        val name = bee == null ? "empty" : bee.getBeeType().getName();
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
        val texture = Utils.getTexturedItemStack("honeycomb");

        val outData = new AdvancedModTransfer().writeItem(texture);
        if (bee == null) {
            outData.send("bss:open_empty_slot", user);
        } else {
            var beeType = bee.getBeeType();
            outData.writeString(beeType.getRarity().toString())
                    .writeItem(Utils.getProfileSkull("bee/" + beeType.getName() + "_bee"))
                    .writeString(beeType.getLocalizedName())
                    .writeInt(beeType.getDamage())
                    .writeInt(bee.getGatherAmount())
                    .writeInt(bee.getProductionAmount())
                    .writeInt(bee.getLevel())
                    .writeLong(bee.getBond())
                    .writeLong(bondPerLevel.higherKey(bee.getBond()))
                    .writeBoolean(bee.isGifted())
                    .send("bss:open_slot", user);
        }
    }

    @MessageHandler(channel = "bss:slot_item_use")
    public void useItem(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        val index = data.readInt();
        val itemName = data.readString();
        var amount = data.readInt();

        val item = itemService.getItem(itemName);
        val bee = user.getBees().get(index);

        guideService.sendNextPath(user.getPlayer(), 1);

        if (item instanceof Treat treat) {
            beeService.feed(user, bee, treat, amount);
            userService.complete(user, QuestRequirement.FEED_TREAT_TO_BEE, Map.of(itemName, (long) amount));
        } else if (item instanceof Egg egg) {
            if (bee == null) eggService.hatch(egg, user, index);
            else eggService.transform(egg, user, index, bee);
        } else if (item instanceof CertainEgg egg) {
            if (bee == null) certainEggService.hatch(egg, user, index);
            else certainEggService.transform(egg, user, index, bee);
        } else if (item instanceof Jelly jelly) {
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

                        eggService.transform(rarity, user, index, bee, gifted);
                        amount -= i;
                        break forAmount;
                    }
                }

                if (i == amount) {
                    val gifted = Math.random() <= jelly.getGiftedChance();
                    eggService.transform(Bee.Rarity.RARE, user, index, bee, gifted);
                }
            }

            userService.complete(user, QuestRequirement.FEED_TREAT_TO_BEE, Map.of(itemName, (long) amount));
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
