package org.matswuuu.hive.slot;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.game.world.GameWorldService;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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
import org.matswuuu.user.mongo.UserDataService;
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
public final class SlotManager implements MessageListener {

    UserDataService userDataService;
    GameWorldService gameWorldService;

    List<Location> hiveBlocks = new ArrayList<>();
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    UserService userService;
    ItemService itemService;
    BeeService beeService;
    EggService eggService;
    CertainEggService certainEggService;
    GuideService guideService;
    TreeMap<Long, Integer> bondPerLevel;

    @PostConstruct
    public void init() {
        var startWorld = gameWorldService.getGameWorld("start");
        var world = startWorld.getWorld();
        var slotsPoints = gameWorldService.getPoints(startWorld, "hiveslot");
        for (var point : slotsPoints) {
            var v3 = point.getV3();
            var yaw = Float.parseFloat(point.getTag());
            var location = new Location(world, v3.getX(), v3.getY(), v3.getZ(), yaw, 0);

            hiveBlocks.add(location);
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
        var bee = user.getBees().get(index);
        var location = hiveBlocks.get(index);
        var name = bee == null ? "empty" : bee.getBeeType().getName();
        var texture = Utils.getTexturedItemStack(STR."\{name}_slot");

        return new AdvancedModTransfer()
                .writeItem(texture)
                .writeDouble(location.getX() + 0.5)
                .writeDouble(location.getY() - 0.5)
                .writeDouble(location.getZ() + 0.5)
                .writeFloat(location.getYaw());
    }

    private void openSlot(User user, int index) {
        var bees = user.getBees();
        if (bees.size() - 1 < index) return;
        var bee = bees.get(index);
        var texture = Utils.getTexturedItemStack("honeycomb");

        var outData = new AdvancedModTransfer().writeItem(texture);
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
        var index = data.readInt();
        var itemName = data.readString();
        var amount = data.readInt();

        var item = itemService.getItem(itemName);
        var bee = user.getBees().get(index);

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
            var requireRarity = data.readBoolean();
            var rarityRequired = switch (data.readInt()) {
                case 0 -> Bee.Rarity.RARE;
                case 1 -> Bee.Rarity.EPIC;
                case 2 -> Bee.Rarity.LEGENDARY;
                default -> throw new IllegalStateException("Unexpected value: " + data.readInt());
            };
            var requireGiftedness = data.readBoolean();

            forAmount: for (int i = 1; i <= amount; i++) {
                var chances = jelly.getChances();
                var random = new Random().nextInt(100);
                for (var e : chances.entrySet()) {
                    var pair = e.getValue();

                    if ((pair.getFirst() <= random) && (random <= pair.getSecond())) {
                        var rarity = e.getKey();
                        var gifted = Math.random() <= jelly.getGiftedChance();

                        if (!gifted && requireGiftedness) continue;
                        if (requireRarity && (rarity != rarityRequired)) continue;

                        eggService.transform(rarity, user, index, bee, gifted);
                        amount -= i;
                        break forAmount;
                    }
                }

                if (i == amount) {
                    var gifted = Math.random() <= jelly.getGiftedChance();
                    eggService.transform(Bee.Rarity.RARE, user, index, bee, gifted);
                }
            }

            userService.complete(user, QuestRequirement.FEED_TREAT_TO_BEE, Map.of(itemName, (long) amount));
        }

        userRepository.changeItemAmount(user, item, -amount);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onUserJoin(UserJoinEvent event) {
        var user = event.getUser();

        var outData = new AdvancedModTransfer();
        for (int i = 0; i < 25; i++) {
            var slotData = getSlotData(user, i);
            outData.getBuffer().writeBytes(slotData.getBuffer());
        }

        outData.send("bss:create_slots", user);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        var location = event.getClickedBlock().getLocation();
        var index = hiveBlocks.stream()
                .filter(l -> l.equals(location))
                .findFirst()
                .map(hiveBlocks::indexOf)
                .orElse(null);

        if (index == null) return;

        var player = event.getPlayer();
        var user = userDataService.getUser(player);

        openSlot(user, index);
    }

}
