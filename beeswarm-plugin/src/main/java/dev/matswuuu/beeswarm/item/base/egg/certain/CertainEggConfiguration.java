package dev.matswuuu.beeswarm.item.base.egg.certain;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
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
            var name = I18NPattern.CERTAIN_EGG_NAME_PATTERN.formatted(type.name());
            jsonObject.addProperty("name", name);
            jsonObject.addProperty("localizedName", name);
            jsonObject.addProperty("description",
                    I18n.of(I18N.BEESWARM_ITEM_CERTAIN_EGG_DESCRIPTION, type.localizedName()));
            jsonObject.addProperty("beeType", type.name());
            itemsJson.put(name, Map.entry(jsonObject, CertainEgg.class));
        }
    }

}
