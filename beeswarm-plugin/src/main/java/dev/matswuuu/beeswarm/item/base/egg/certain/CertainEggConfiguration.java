package dev.matswuuu.beeswarm.item.base.egg.certain;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.data.item.egg.CertainEgg;
import dev.matswuuu.sprukkit.util.I18n;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class CertainEggConfiguration {

    @Autowired
    public void createCertainEggs(BeeService beeService, Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson) {
        for (var type : beeService.getBeeTypes()) {
            var jsonObject = new JsonObject();
            var beeName = type.getName();
            var name = I18NPattern.CERTAIN_EGG_NAME_PATTERN.formatted(beeName);
            jsonObject.addProperty("type", "certain-egg");
            jsonObject.addProperty("name", name);
            jsonObject.addProperty("description", I18n.of(I18N.BEESWARM_ITEM_CERTAIN_EGG_DESCRIPTION,
                    I18NPattern.BEE_LOCALIZED_NAME_PATTERN.formatted(beeName)));
            jsonObject.addProperty("beeType", type.getName());
            itemsJson.put(name, Map.entry(jsonObject, CertainEgg.class));
        }
    }

}
