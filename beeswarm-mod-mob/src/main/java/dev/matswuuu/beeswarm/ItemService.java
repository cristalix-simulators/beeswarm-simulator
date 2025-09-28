package dev.matswuuu.beeswarm;

import com.google.gson.JsonDeserializer;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.UndefinedItem;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import lombok.val;

import java.time.Duration;

@Component
public class ItemService implements Manager {

    @Override
    public void initialize() {
        JsonUtils.customize(gsonBuilder ->
            gsonBuilder.registerTypeAdapter(AbstractItem.class, (JsonDeserializer<AbstractItem>) (jsonElement, type, context) -> {
                val obj = jsonElement.getAsJsonObject();
                val itemType = obj.get("type").getAsString();
                val itemClass = AbstractItem.TYPE_MAP.get(itemType);
                if (itemClass == null) {
                    return new UndefinedItem();
                }

                val itemJson = obj.get("item").getAsJsonObject();
                return context.deserialize(itemJson, itemClass);
            })
        );
        JsonUtils.customize(gsonBuilder ->
            gsonBuilder.registerTypeAdapter(Stat.class, (JsonDeserializer<Stat>) (jsonElement, type, context) -> {
                val obj = jsonElement.getAsJsonObject();
                val statType = obj.get("type").getAsString();
                val statClass = Stat.TYPE_MAP.get(statType);
                return context.deserialize(jsonElement, statClass);
            })
        );
        JsonUtils.customize(gsonBuilder ->
            gsonBuilder.registerTypeAdapter(Duration.class, (JsonDeserializer<Duration>) (jsonElement, type, context) ->
                    Duration.parse(jsonElement.getAsString())
            )
        );
    }

}
