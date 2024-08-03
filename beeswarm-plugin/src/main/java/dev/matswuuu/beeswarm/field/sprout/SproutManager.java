package dev.matswuuu.beeswarm.field.sprout;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;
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

    FieldService fieldService;
    Map<String, Field> fields;
    Map<String, JsonObject> sproutsJson;
    Map<String, BoundingBox> uniqueBoundingBoxes;

    public Sprout createSprout(UUID summoner, Field field, String sproutName) {
        var jsonObject = sproutsJson.get(sproutName);
        var min = jsonObject.get("min").getAsLong();
        var max = jsonObject.get("max").getAsLong();
        var required = new Random().nextLong(min, max) *
                (field.getBeesRequired() + 1) / 200D;;
        Set<Sprout.SproutItem> items = GlobalSerializers.fromJson(
                jsonObject.get("items"), new TypeToken<Set<Sprout.SproutItem>>(){}.getType());

        var boundingBox = (AxisAlignedBB) uniqueBoundingBoxes.get(sproutName);
        var mid = boundingBox.getCenter();
        mid.setY(boundingBox.getMinY());

        var fieldMid = fieldService.getMid(field).clone().add(0, 15, 0);
        var worldText = Wada.get().getWorldTextModule().createWorldText("?/?",
                fieldMid, true, Color.DARKEST_GREY, 15);

        return Sprout.builder()
                .summoner(summoner)
                .name(sproutName)
                .required((long) required)
                .items(items)
                .mid(mid)
                .worldText(worldText)
                .build();
    }

    public Map<Field, Sprout> getSprouts() {
        return fields.values().stream()
                .filter(v -> v.getSprout() != null)
                .collect(Collectors.toMap(v -> v, Field::getSprout));
    }

//    todo: ask Falmer
//    private void sendWorldText(WorldText worldText) {
//        var world = worldText.getLocation().getWorld();
//
//        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
//            var player = user.getPlayer();
//            if (player.getWorld().equals(world)) worldText.send(player);
//        }
//    }

//    @GenericEventHandler
//    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
//        var user = event.getGamePlayer();
//        var player = user.getPlayer();
//
//        for (var sprout : sprouts.values())
//            for (var data : sprout.getActive().keySet())
//                data.getWorldText().send(player);
//    }
//
//    @EventHandler
//    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
//        var player = event.getPlayer();
//        var playerWorld = player.getWorld();
//
//        for (var sprout : sprouts.values()) {
//            for (var data : sprout.getActive().keySet()) {
//                var worldText = data.getWorldText();
//                if (worldText.getLocation().getWorld().equals(playerWorld)) worldText.send(player);
//                else worldText.remove(player);
//            }
//        }
//    }

}
