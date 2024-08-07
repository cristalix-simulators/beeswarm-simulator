package dev.matswuuu.beeswarm.field.sprout;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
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
        var worldTextModule = Wada.get().getWorldTextModule();
        var worldText = worldTextModule.createWorldText("0/" + Utils.formatNumber(required),
                fieldMid, true, Color.DARKEST_GREY, 15);
        worldTextModule.addTextGlobal(worldText);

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

}
