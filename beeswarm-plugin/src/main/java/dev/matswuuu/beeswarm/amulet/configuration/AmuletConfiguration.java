package dev.matswuuu.beeswarm.amulet.configuration;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.usable.lootbox.LootboxItem;
import dev.matswuuu.beeswarm.data.item.usable.lootbox.ModifierLootboxItem;
import dev.matswuuu.beeswarm.item.ItemProvider;
import dev.matswuuu.beeswarm.item.modifier.configuration.ItemModifierConfiguration;
import dev.matswuuu.beeswarm.util.I18n;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import ru.cristalix.core.GlobalSerializers;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ConfigurationProperties("beeswarm.amulet")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletConfiguration {

    List<AmuletDefinition> amulets;
    int upgradeLevelPeriod;
    double upgradePriceMultiplier;
    Map<String, Map<String, Long>> changeReward;

    public Map<String, AmuletDefinition> getAmuletMap() {
        var linkedMap = new LinkedHashMap<String, AmuletDefinition>();
        for (var amuletDefinition : amulets) {
            linkedMap.put(amuletDefinition.getName(), amuletDefinition);
        }
        return linkedMap;
    }

    @Bean
    public ItemProvider amuletItemProvider() {
        return () -> {
            var properties = new HashMap<String, Map.Entry<JsonObject, Class<?>>>();

            for (var amuletDefinition : amulets) {
                var json = new JsonObject();
                json.addProperty("type", "amulet");
                json.addProperty("name", amuletDefinition.getName());
                json.addProperty("part", amuletDefinition.getKey().name());
                properties.put(amuletDefinition.getName(), Map.entry(json, Amulet.class));
            }

            return properties;
        };
    }

}