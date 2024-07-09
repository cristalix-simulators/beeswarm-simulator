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
        for (var sprout : gsonList)
            sprouts.put(sprout.getName(), sprout);
    }

    @SuppressWarnings("deprecation")
    public void spawnSprout(User sender, Field field, String sproutName) {
//        var sprout = sprouts.get(sproutName);
//        if (sprout.getActive().containsValue(field)) {
//            if (sender != null) MessageUtil.sendMessage(sender, "beeswarm.sprout.hasalreadyspawned");
//            return;
//        }
//
//        var fieldName = field.getLocalizedName();
//        var component = sender == null ?
//            new TranslatableComponent(I18n.of("beeswarm.sprout.spawned", fieldName)) :
//            new TranslatableComponent(I18n.of("beeswarm.sprout.playerspawned", sender.getPlayer().getName(), fieldName));
//        Bukkit.broadcast(component);
//
//        var fieldMid = fieldService.getMid(field);
//        var sproutMid = sprout.getMid();
//        var world = beeSwarmWorldService.getWorldData(field.getWorld()).getWorld();
//        var differenceX = fieldMid.getX() - sproutMid.getX();
//        var differenceY = fieldMid.getY() - sproutMid.getY();
//        var differenceZ = fieldMid.getZ() - sproutMid.getZ();
//        var sproutBlocks = sprout.getBlocks().stream()
//                .collect(Collectors.toMap(origin -> origin, target -> new Location(world, target.getX() + differenceX,
//                        target.getY() + differenceY, target.getZ() + differenceZ).getBlock()));
//
//        for (var e : sproutBlocks.entrySet()) {
//            var origin = e.getKey();
//            var target = e.getValue();
//            target.setType(origin.getType());
//            target.setData(origin.getData());
//        }
//
//        var uuid = sender == null ? null : sender.getUuid();
//
//        var random = new Random();
//        var required = random.nextLong(sprout.getMinPollen(), sprout.getMaxPollen()) *
//                (field.getBeesRequired() + 1) / 200d;
//
//        var worldText = Wada.get().getWorldTextModule().createWorldText("?/?",
//                fieldMid.clone().add(0, 15, 0), true, Color.DARKEST_GREY, 15);
//        sendWorldText(worldText);
//
//        var sproutData = new SproutData(uuid, sproutBlocks.values(), (long) required, worldText);
//        sprout.getActive().put(sproutData, field);
    }

    private void removeSprout(Sprout sprout, SproutData data) {
        sprout.getActive().remove(data);

        for (var b : data.getBlocks())
            b.setType(Material.AIR);

        var worldText = data.getWorldText();
        for (var user : userDataService.getOnlineUsers())
            worldText.remove(user.getPlayer());
    }

    private void popSprout(Sprout sprout, SproutData data) {
        var field = sprout.getActive().get(data);
        removeSprout(sprout, data);

        var owner = data.getOwner();
        var required = data.getRequired();
        var rewards = sprout.getItems().stream()
                .filter(i -> i.color() == field.getFieldColor() || i.color() == Field.FieldColor.ANY)
                .toList();

        var random = new Random();
        for (var e : data.getCollected().entrySet()) {
            var uuid = e.getKey();
            var player = Bukkit.getPlayer(uuid);
            if ((player == null) || !player.isOnline()) continue;

            var pollen = e.getValue();
            var rewardPercent = pollen / (double) required;
            if (owner == uuid) rewardPercent += 0.1;

            var receivedRewards = new HashMap<String, Integer>();
            for (var reward : rewards) {
                var min = reward.min();
                var max = reward.max();
                var amount = min >= max ? max : random.nextInt(min, max);
                amount = (int) (amount * rewardPercent);

                if (amount >= 1) receivedRewards.put(reward.itemName(), amount);
            }

            User user = player.getBungeePlayer();
            var components = new ArrayList<BaseComponent>();
            for (var e1 : receivedRewards.entrySet()) {
                var item = itemService.getItem(e1.getKey());
                var amount = e1.getValue();

                userRepository.changeItemAmount(user, item, amount);
                components.add(new TranslatableComponent(
                        I18n.of(item.getLocalizedName(), I18n.of("beeswarm.util.amount", amount))));

            }

            var component = new TranslatableComponent("beeswarm.sprout.pop");
            component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    components.toArray(BaseComponent[]::new)));

            player.sendMessage(component);
        }
    }

    private void sendWorldText(WorldText worldText) {
        var world = worldText.getLocation().getWorld();

        for (var user : userDataService.getOnlineUsers()) {
            var player = user.getPlayer();
            if (player.getWorld().equals(world)) worldText.send(player);
        }
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        var user = event.getUser();
        var player = user.getPlayer();

        for (var sprout : sprouts.values())
            for (var data : sprout.getActive().keySet())
                data.getWorldText().send(player);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        var playerWorld = player.getWorld();

        for (var sprout : sprouts.values()) {
            for (var data : sprout.getActive().keySet()) {
                var worldText = data.getWorldText();
                if (worldText.getLocation().getWorld().equals(playerWorld)) worldText.send(player);
                else worldText.remove(player);
            }
        }
    }

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof MagicBean magicBean)) return;

        var user = event.getUser();
        if (fieldService.isOnField(user)) return;

        var time = user.getPlayer().getWorld().getTime();
        var day = (time < 12_300) || (time > 23_850);
        var sproutName = magicBean.getSprouts().get();
        if (sproutName.equals("commonsprout") && !day) sproutName = "moonsprout";

        var field = fieldService.getField(user);
        spawnSprout(user, field, sproutName);

        userRepository.changeItemAmount(user, magicBean, -1);
    }

    @EventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        var user = event.getUser();
        var pollen = event.getPollen();
        var fb = event.getFlowerBlock();
        var field = fieldService.getField(fb);
        if (field == null) return;

        for (var v : sprouts.values()) {
            for (var e : v.getActive().entrySet()) {
                if (e.getValue().equals(field)) {
                    var collected = e.getKey().getCollected();
                    collected.compute(user.getId(), (_, v1) -> (long) ((v1 == null) ? pollen : v1 + pollen));
                    break;
                }
            }
        }
    }

    @Override
    public Sprout deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var description = jsonObject.get("description").getAsString();
        var pollenObject = jsonObject.get("pollen").getAsJsonObject();
        var minPollen = pollenObject.get("min").getAsLong();
        var maxPollen = pollenObject.get("max").getAsLong();
        var items = new HashSet<Sprout.SproutItem>();
        for (var e : jsonObject.get("items").getAsJsonObject().entrySet()) {
            var obj = e.getValue().getAsJsonObject();
            var min = obj.get("min").getAsInt();
            var max = obj.get("max").getAsInt();
            var color = Field.FieldColor.valueOf(obj.get("color").getAsString());

            items.add(new Sprout.SproutItem(e.getKey(), min, max, color));
        }

//        var pair = beeSwarmWorldService.getSchematicAndWorld(name);
//        var world = pair.getFirst().getWorld();
//        var schematic = pair.getSecond();
//
//        var blocks = beeSwarmWorldService.getVolume(world, schematic).stream()
//                .map(Location::getBlock)
//                .toList();
//        var v3 = schematic.getCenter();
//        var mid = new Location(world, v3.getX(), v3.getY(), v3.getZ());

//        return new Sprout(name, localizedName, description, blocks, mid,
//                minPollen, maxPollen, items);
        return null;
    }

    public class Updater extends BukkitRunnable {

        @Override
        public void run() {
            var current = System.currentTimeMillis();
            for (var sprout : Set.copyOf(sprouts.values())) {
                for (var data : Set.copyOf(sprout.getActive().keySet())) {
                    if (data.getTimeCreated() < current - TimeUnit.MINUTES.toMillis(5)) {
                        removeSprout(sprout, data);
                        return;
                    }

                    long collected = data.getCollected().values().stream()
                            .reduce(0L, Long::sum);
                    var required = data.getRequired();

                    if (collected >= required) {
                        popSprout(sprout, data);
                        return;
                    }

                    var worldText = data.getWorldText();
                    worldText.setText(STR."\{Utils.formatNumber(collected)}/\{Utils.formatNumber(required)}");
                }
            }
        }

    }

}
