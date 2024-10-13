package dev.matswuuu.beeswarm.item.base.egg.certain;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.hive.bee.BeeType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.i18n.I18n;

import java.util.List;
import java.util.Map;

@Configuration
public class CertainEggConfiguration {

    @Autowired
    public void createCertainEggs(List<BeeType> beeTypes, Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson) {
        for (var type : beeTypes) {
            var jsonObject = new JsonObject();
            var name = I18NPattern.CERTAIN_EGG_NAME_PATTERN.formatted(type.getName());
            jsonObject.addProperty("name", name);
            jsonObject.addProperty("localizedName", "certain-egg");
            jsonObject.addProperty("description",
                    I18n.of("beeswarm.item.certain-egg.description", type.getLocalizedName()));
            jsonObject.addProperty("beeType", type.getName());
            itemsJson.put(name, Map.entry(jsonObject, CertainEgg.class));
        }
    }

}
