package dev.matswuuu.beeswarm.description.handler.item;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.description.handler.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.data.item.equipable.ArmorItem;
import dev.matswuuu.beeswarm.data.item.equipable.Tool;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.utils.StatUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EquipmentItemJsonDescriptionHandler implements JsonDescriptionHandler {

    StatService statService;

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of(ArmorItem.class, Tool.class);
    }

    @Override
    public List<String> getListDescription(JsonObject jsonObject) {
        var buffs = StatUtil.fromJson(jsonObject.get("buffs"));
        return statService.getCharacteristics(buffs, true);
    }

}
