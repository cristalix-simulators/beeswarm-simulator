package dev.matswuuu.beeswarm.item.special.sprout;

import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.special.sprout.data.MagicBean;
import dev.matswuuu.beeswarm.item.special.sprout.data.Sprout;
import dev.matswuuu.beeswarm.item.special.sprout.data.SproutData;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.worldtext.WorldText;
import ru.cristalix.wada.util.Color;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutManager {

    GameWorldService gameWorldService;
    GamePlayerService gamePlayerService;
    UserRepository userRepository;
    ItemService itemService;
    FieldService fieldService;
    Map<String, Sprout> sprouts;
    Wada wada;

    @SuppressWarnings("deprecation")
    public void spawnSprout(User sender, Field field, String sproutName) {
        var sprout = sprouts.get(sproutName);
        if (sprout.getActive().containsValue(field)) {
            if (sender != null) MessageUtil.sendMessage(sender, "beeswarm.sprout.hasalreadyspawned");
            return;
        }

        var fieldName = field.getLocalizedName();
        var component = sender == null ?
            new TranslatableComponent(I18n.of("beeswarm.sprout.spawned", fieldName)) :
            new TranslatableComponent(I18n.of("beeswarm.sprout.playerspawned",
                    sender.getPlayer().getName(), fieldName));
        Bukkit.broadcast(component);

        var fieldMid = fieldService.getMid(field);
        var sproutMid = sprout.getMid();
        var world = gameWorldService.getGameWorld(field.getWorld()).getWorld();
        var differenceX = fieldMid.getX() - sproutMid.getX();
        var differenceY = fieldMid.getY() - sproutMid.getY();
        var differenceZ = fieldMid.getZ() - sproutMid.getZ();
        var sproutBlocks = sprout.getBlocks().stream()
                .collect(Collectors.toMap(origin -> origin, target -> new Location(world, target.getX() + differenceX,
                        target.getY() + differenceY, target.getZ() + differenceZ).getBlock()));

        for (var e : sproutBlocks.entrySet()) {
            var origin = e.getKey();
            var target = e.getValue();
            target.setType(origin.getType());
            target.setData(origin.getData());
        }

        var uuid = sender == null ? null : sender.getId();

        var random = new Random();
        var required = random.nextLong(sprout.getMinPollen(), sprout.getMaxPollen()) *
                (field.getBeesRequired() + 1) / 200d;

        var worldText = wada.getWorldTextModule().createWorldText("?/?",
                fieldMid.clone().add(0, 15, 0), true, Color.DARKEST_GREY, 15);
        sendWorldText(worldText);

        var sproutData = new SproutData(uuid, sproutBlocks.values(), (long) required, worldText);
        sprout.getActive().put(sproutData, field);
    }

    void removeSprout(Sprout sprout, SproutData data) {
        sprout.getActive().remove(data);

        for (var b : data.getBlocks())
            b.setType(Material.AIR);

        var worldText = data.getWorldText();
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class))
            worldText.remove(user.getPlayer());
    }

    public void popSprout(Sprout sprout, SproutData data) {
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

        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var player = user.getPlayer();
            if (player.getWorld().equals(world)) worldText.send(player);
        }
    }

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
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
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<MagicBean> event) {
//        if (!(event.getItem() instanceof MagicBean magicBean)) return;
//
//        var user = event.getGamePlayer();
//        if (fieldService.verifyOnField(user)) return;
//
//        var time = user.getPlayer().getWorld().getTime();
//        var day = (time < 12_300) || (time > 23_850);
//        var sproutName = magicBean.getSprouts().get();
//        if (sproutName.equals("commonsprout") && !day) sproutName = "moonsprout";
//
//        var field = fieldService.getField(user);
//        spawnSprout(user, field, sproutName);
//
//        userRepository.changeItemAmount(user, magicBean, -1);
    }

    @EventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        var user = event.getGamePlayer();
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

}
