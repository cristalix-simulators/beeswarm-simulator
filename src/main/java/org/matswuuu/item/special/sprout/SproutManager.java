package org.matswuuu.item.special.sprout;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.*;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.event.user.UserCollectPollenEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldService;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.module.worldtext.WorldText;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class SproutManager implements InitializableManager, JsonDeserializer<Sprout> {

    Map<String, Sprout> sprouts = new HashMap<>();
    GsonManager gsonManager;
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    UserDataService userDataService;
    ItemService itemService;
    FieldService fieldService;

    @Override
    public void initialize() {
        List<Sprout> gsonList = gsonManager.getGsonList("sprout.json", Sprout.class);
        for (val sprout : gsonList)
            sprouts.put(sprout.getName(), sprout);
    }

    @SuppressWarnings("deprecation")
    public void spawnSprout(User sender, Field field, String sproutName) {
//        val sprout = sprouts.get(sproutName);
//        if (sprout.getActive().containsValue(field)) {
//            if (sender != null) MessageUtil.sendMessage(sender, "beeswarm.sprout.hasalreadyspawned");
//            return;
//        }
//
//        val fieldName = field.getLocalizedName();
//        val component = sender == null ?
//            new TranslatableComponent(I18n.of("beeswarm.sprout.spawned", fieldName)) :
//            new TranslatableComponent(I18n.of("beeswarm.sprout.playerspawned", sender.getPlayer().getName(), fieldName));
//        Bukkit.broadcast(component);
//
//        val fieldMid = fieldService.getMid(field);
//        val sproutMid = sprout.getMid();
//        val world = beeSwarmWorldService.getWorldData(field.getWorld()).getWorld();
//        val differenceX = fieldMid.getX() - sproutMid.getX();
//        val differenceY = fieldMid.getY() - sproutMid.getY();
//        val differenceZ = fieldMid.getZ() - sproutMid.getZ();
//        val sproutBlocks = sprout.getBlocks().stream()
//                .collect(Collectors.toMap(origin -> origin, target -> new Location(world, target.getX() + differenceX,
//                        target.getY() + differenceY, target.getZ() + differenceZ).getBlock()));
//
//        for (val e : sproutBlocks.entrySet()) {
//            val origin = e.getKey();
//            val target = e.getValue();
//            target.setType(origin.getType());
//            target.setData(origin.getData());
//        }
//
//        val uuid = sender == null ? null : sender.getUuid();
//
//        val random = new Random();
//        val required = random.nextLong(sprout.getMinPollen(), sprout.getMaxPollen()) *
//                (field.getBeesRequired() + 1) / 200d;
//
//        val worldText = Wada.get().getWorldTextModule().createWorldText("?/?",
//                fieldMid.clone().add(0, 15, 0), true, Color.DARKEST_GREY, 15);
//        sendWorldText(worldText);
//
//        val sproutData = new SproutData(uuid, sproutBlocks.values(), (long) required, worldText);
//        sprout.getActive().put(sproutData, field);
    }

    private void removeSprout(Sprout sprout, SproutData data) {
        sprout.getActive().remove(data);

        for (val b : data.getBlocks())
            b.setType(Material.AIR);

        val worldText = data.getWorldText();
        for (val user : userDataService.getOnlineUsers())
            worldText.remove(user.getPlayer());
    }

    private void popSprout(Sprout sprout, SproutData data) {
        val field = sprout.getActive().get(data);
        removeSprout(sprout, data);

        val owner = data.getOwner();
        val required = data.getRequired();
        val rewards = sprout.getItems().stream()
                .filter(i -> i.color() == field.getFieldColor() || i.color() == Field.FieldColor.ANY)
                .toList();

        val random = new Random();
        for (val e : data.getCollected().entrySet()) {
            val uuid = e.getKey();
            val player = Bukkit.getPlayer(uuid);
            if ((player == null) || !player.isOnline()) continue;

            val pollen = e.getValue();
            var rewardPercent = pollen / (double) required;
            if (owner == uuid) rewardPercent += 0.1;

            val receivedRewards = new HashMap<String, Integer>();
            for (val reward : rewards) {
                val min = reward.min();
                val max = reward.max();
                var amount = min >= max ? max : random.nextInt(min, max);
                amount = (int) (amount * rewardPercent);

                if (amount >= 1) receivedRewards.put(reward.itemName(), amount);
            }

            User user = player.getBungeePlayer();
            val components = new ArrayList<BaseComponent>();
            for (val e1 : receivedRewards.entrySet()) {
                val item = itemService.getItem(e1.getKey());
                val amount = e1.getValue();

                userRepository.changeItemAmount(user, item, amount);
                components.add(new TranslatableComponent(
                        I18n.of(item.getLocalizedName(), I18n.of("beeswarm.util.amount", amount))));

            }

            val component = new TranslatableComponent("beeswarm.sprout.pop");
            component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    components.toArray(BaseComponent[]::new)));

            player.sendMessage(component);
        }
    }

    private void sendWorldText(WorldText worldText) {
        val world = worldText.getLocation().getWorld();

        for (val user : userDataService.getOnlineUsers()) {
            var player = user.getPlayer();
            if (player.getWorld().equals(world)) worldText.send(player);
        }
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        val user = event.getUser();
        val player = user.getPlayer();

        for (val sprout : sprouts.values())
            for (val data : sprout.getActive().keySet())
                data.getWorldText().send(player);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        val playerWorld = player.getWorld();

        for (val sprout : sprouts.values()) {
            for (val data : sprout.getActive().keySet()) {
                val worldText = data.getWorldText();
                if (worldText.getLocation().getWorld().equals(playerWorld)) worldText.send(player);
                else worldText.remove(player);
            }
        }
    }

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof MagicBean magicBean)) return;

        val user = event.getUser();
        if (fieldService.isOnField(user)) return;

        val time = user.getPlayer().getWorld().getTime();
        val day = (time < 12_300) || (time > 23_850);
        var sproutName = magicBean.getSprouts().get();
        if (sproutName.equals("commonsprout") && !day) sproutName = "moonsprout";

        val field = fieldService.getField(user);
        spawnSprout(user, field, sproutName);

        userRepository.changeItemAmount(user, magicBean, -1);
    }

    @EventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        val user = event.getUser();
        val pollen = event.getPollen();
        val fb = event.getFlowerBlock();
        val field = fieldService.getField(fb);
        if (field == null) return;

        for (val v : sprouts.values()) {
            for (val e : v.getActive().entrySet()) {
                if (e.getValue().equals(field)) {
                    val collected = e.getKey().getCollected();
                    collected.compute(user.getId(), (_, v1) -> (long) ((v1 == null) ? pollen : v1 + pollen));
                    break;
                }
            }
        }
    }

    @Override
    public Sprout deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val pollenObject = jsonObject.get("pollen").getAsJsonObject();
        val minPollen = pollenObject.get("min").getAsLong();
        val maxPollen = pollenObject.get("max").getAsLong();
        val items = new HashSet<Sprout.SproutItem>();
        for (val e : jsonObject.get("items").getAsJsonObject().entrySet()) {
            val obj = e.getValue().getAsJsonObject();
            val min = obj.get("min").getAsInt();
            val max = obj.get("max").getAsInt();
            val color = Field.FieldColor.valueOf(obj.get("color").getAsString());

            items.add(new Sprout.SproutItem(e.getKey(), min, max, color));
        }

//        val pair = beeSwarmWorldService.getSchematicAndWorld(name);
//        val world = pair.getFirst().getWorld();
//        val schematic = pair.getSecond();
//
//        val blocks = beeSwarmWorldService.getVolume(world, schematic).stream()
//                .map(Location::getBlock)
//                .toList();
//        val v3 = schematic.getCenter();
//        val mid = new Location(world, v3.getX(), v3.getY(), v3.getZ());

//        return new Sprout(name, localizedName, description, blocks, mid,
//                minPollen, maxPollen, items);
        return null;
    }

    @RepeatingTask(period = 40)
    public class Updater extends BukkitRunnable {

        @Override
        public void run() {
            val current = System.currentTimeMillis();
            for (val sprout : Set.copyOf(sprouts.values())) {
                for (val data : Set.copyOf(sprout.getActive().keySet())) {
                    if (data.getTimeCreated() < current - TimeUnit.MINUTES.toMillis(5)) {
                        removeSprout(sprout, data);
                        return;
                    }

                    long collected = data.getCollected().values().stream()
                            .reduce(0L, Long::sum);
                    val required = data.getRequired();

                    if (collected >= required) {
                        popSprout(sprout, data);
                        return;
                    }

                    val worldText = data.getWorldText();
                    worldText.setText(STR."\{Utils.formatNumber(collected)}/\{Utils.formatNumber(required)}");
                }
            }
        }

    }

}
