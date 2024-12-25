package dev.matswuuu.beeswarm.field.sprout;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.data.world.construction.sprout.SproutConstruction;
import dev.matswuuu.beeswarm.event.construction.ConstructionCreatedEvent;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.event.field.sprout.SproutRemoveEvent;
import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.utils.BlockUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutManager {

    GameWorldService gameWorldService;
    SproutConfiguration sproutConfiguration;
    @Qualifier("sproutsJson")
    Map<String, JsonObject> sproutsJson;
    Map<String, BoundingBox> uniqueBoundingBoxes;
    Map<String, Field> fields;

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
        Set<Sprout.SproutRewardItem> items = GlobalSerializers.fromJson(
                jsonObject.get("items"), new TypeToken<Set<Sprout.SproutRewardItem>>(){}.getType());

        var boundingBox = (AxisAlignedBB) uniqueBoundingBoxes.get(sproutName);
        var mid = boundingBox.getCenter();
        mid.setY(boundingBox.getMinY());

        var fieldMid = field.getBoundingBox().getMid().clone().add(0, 15, 0);
        var worldTextModule = Wada.get().getWorldTextModule();
        var worldText = worldTextModule.createWorldText(
                "?/%s".formatted(Utils.formatNumber(required)),
                fieldMid,
                true,
                Color.DARKEST_GREY,
                15
        );
        worldTextModule.addTextGlobal(worldText);

        var construction = createConstruction(field, mid, sproutName);
        var sprout = Sprout.builder()
                .field(field.getName())
                .removeTime(TimeUtil.now() + sproutConfiguration.getFadeTime().toMillis())
                .summoner(summoner == null ? null : summoner.getId())
                .name(sproutName)
                .health((long) required)
                .reward(items)
                .worldText(worldText)
                .construction(construction)
                .build();
        field.setSprout(sprout);

        new UserSproutSpawnEvent(summoner, field, sprout).callEvent();
        new ConstructionCreatedEvent(construction).callEvent();
    }

    public void removeSprout(Field field) {
        var sprout = field.getSprout();
        new SproutRemoveEvent(field, sprout).callEvent();
        new ConstructionRemovedEvent(sprout.getConstruction(),
                ConstructionRemovedEvent.RemoveCause.CUSTOM).callEvent();
        field.setSprout(null);
        Wada.get().getWorldTextModule().removeTextGlobal(sprout.getWorldText());
        ModTransferManager.get().sendAll(ModTransferChannel.SPROUT_REMOVE, field.getName());
    }

    public void sendInfo(Player player, Field field) {
        var sprout = field.getSprout();
        ModTransferManager.get().send(ModTransferChannel.SPROUT_SPAWN, player,
                field.getName(),
                sprout.getWorldText().getUuid(),
                I18NPattern.SPROUT_LOCALIZED_NAME_PATTERN.formatted(sprout.getName()),
                (int) sprout.getHealth(),
                sprout.getRemoveTime()
        );
    }

    public Map<UUID, Double> getRewardedPlayers(Sprout sprout) {
        var required = sprout.getHealth();

        Map<UUID, Double> map = new HashMap<>();
        for (var e : sprout.getCollected().entrySet()) {
            var rewardPercent = e.getValue() / (double) required;
            map.put(e.getKey(), Math.min(rewardPercent, 0.9));
        }

        map = map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit((long) Math.ceil(map.size() * 0.4))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        var summoner = sprout.getSummoner();
        if (summoner != null) map.merge(summoner, 0.1, Double::sum);

        return map;
    }

    public Collection<Sprout> getSprouts() {
        return fields.values().stream()
                .map(Field::getSprout)
                .filter(Objects::nonNull)
                .toList();
    }

}
