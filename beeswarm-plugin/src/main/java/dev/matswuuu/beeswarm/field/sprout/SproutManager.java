package dev.matswuuu.beeswarm.field.sprout;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.data.world.construction.sprout.SproutConstruction;
import dev.matswuuu.beeswarm.event.construction.ConstructionCreatedEvent;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutManager {

    GameWorldService gameWorldService;
    SproutConfiguration sproutConfiguration;
    Map<String, Field> fields;
    @Qualifier("sproutsJson")
    Map<String, JsonObject> sproutsJson;
    Map<String, BoundingBox> uniqueBoundingBoxes;

    private String getRandomSproutName() {
        var time = Bukkit.getWorlds().getFirst().getTime();
        var day = (time < 12_300) || (time > 23_850);

        var sproutName = sproutConfiguration.getSproutChances().get();
        return sproutName.equals(SproutName.COMMON_SPROUT) && !day ?
                SproutName.MOON_SPROUT : sproutName;
    }

    private SproutConstruction createConstruction(Field field, Location sproutMid, String key) {
        var fieldMid = field.getBoundingBox().getMid();
        var world = gameWorldService.getGameWorld(field.getWorld()).getWorld();
        var blocks = uniqueBoundingBoxes.get(key).getBlocks();
        var vectors = BlockUtil.blocksToVectors(
                BlockUtil.copyBlocks(fieldMid, sproutMid, world, blocks));

        return new SproutConstruction(world, vectors);
    }

    public void spawnSprout(User summoner, Field field) {
        var sproutName = getRandomSproutName();
        var jsonObject = sproutsJson.get(sproutName);
        var min = jsonObject.get("min").getAsLong();
        var max = jsonObject.get("max").getAsLong();
        var required = new Random().nextLong(min, max) *
                (field.getBeesRequired() + 1) / 200D;
        Set<Sprout.SproutItem> items = GlobalSerializers.fromJson(
                jsonObject.get("items"), new TypeToken<Set<Sprout.SproutItem>>(){}.getType());

        var boundingBox = (AxisAlignedBB) uniqueBoundingBoxes.get(sproutName);
        var mid = boundingBox.getCenter();
        mid.setY(boundingBox.getMinY());

        var fieldMid = field.getBoundingBox().getMid().clone().add(0, 15, 0);
        var worldTextModule = Wada.get().getWorldTextModule();
        var worldText = worldTextModule.createWorldText(
                "0/%s".formatted(Utils.formatNumber(required)),
                fieldMid,
                true,
                Color.DARKEST_GREY,
                15
        );
        worldTextModule.addTextGlobal(worldText);

        var construction = createConstruction(field, mid, sproutName);
        var sprout = Sprout.builder()
                .summoner(summoner == null ? null : summoner.getId())
                .name(sproutName)
                .required((long) required)
                .items(items)
                .worldText(worldText)
                .construction(construction)
                .build();
        field.setSprout(sprout);

        new UserSproutSpawnEvent(summoner, field, sprout).callEvent();
        new ConstructionCreatedEvent(construction).callEvent();
    }

    public Map<Field, Sprout> getSprouts() {
        return fields.values().stream()
                .filter(v -> v.getSprout() != null)
                .collect(Collectors.toMap(v -> v, Field::getSprout));
    }

    public void removeSprout(Sprout sprout) {
        fields.values().stream()
                .filter(field -> sprout.equals(field.getSprout()))
                .findFirst()
                .ifPresent(field -> {
                    new ConstructionRemovedEvent(sprout.getConstruction(),
                            ConstructionRemovedEvent.RemoveCause.CUSTOM).callEvent();
                    field.setSprout(null);
                });
    }

}
