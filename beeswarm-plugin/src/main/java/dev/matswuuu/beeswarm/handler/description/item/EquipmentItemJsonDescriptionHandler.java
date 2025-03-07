package dev.matswuuu.beeswarm.handler.description.item;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.handler.description.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.item.shopitem.armor.ArmorItem;
import dev.matswuuu.beeswarm.item.shopitem.tool.Tool;
import dev.matswuuu.beeswarm.service.stat.StatService;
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
        var buffs = StatUtil.fromJson(jsonObject.getAsJsonObject("buffs"));
        return statService.getCharacteristics(buffs, true);
    }

}
