package dev.matswuuu.beeswarm.item.lootbox;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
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
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.GlobalSerializers;

import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties("beeswarm.item.lootbox.modifier")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LootboxModifierConfiguration {

    double rewardProbability;
    Map<String, Map<ModifierRarity, Double>> probability;

    @Bean
    public ItemProvider modifierItemProvider(ItemModifierConfiguration itemModifierConfiguration) {
        return () -> {
            var properties = new HashMap<String, Map.Entry<JsonObject, Class<?>>>();

            for (var colorName : itemModifierConfiguration.getColors()) {
                for (var e : probability.entrySet()) {
                    var lootboxRarity = e.getKey();
                    var probabilities = e.getValue();
                    var probabilityJson = GlobalSerializers.toJsonTree(probabilities);

                    var rewards = new JsonArray();
                    int i = 0;
                    for (var gem : itemModifierConfiguration.getGems()) {
                        var json = new JsonObject();
                        json.addProperty("clazz", "item-modifier");
                        json.addProperty("name", "%s-%s".formatted(colorName, gem));
                        json.addProperty("probability", i++ == 0 ? 1 : rewardProbability);
                        json.add("rarities", probabilityJson);
                        rewards.add(json);
                        if (i == 4) break;
                    }

                    var name = "%s-modifier-%s-lootbox".formatted(colorName, lootboxRarity);
                    var json = new JsonObject();
                    json.addProperty("type", AbstractItem.getType(ModifierLootboxItem.class));
                    json.addProperty("name", name);
                    json.addProperty("texture", "%s-lootbox".formatted(lootboxRarity));
                    json.addProperty("localizedName",
                            I18n.of(I18N.BEESWARM_ITEM_MODIFIER_LOOTBOX_LOCALIZED_NAME, I18NPattern.MODIFIER_COLOR.formatted(colorName)));
                    json.addProperty("description", I18N.BEESWARM_ITEM_MODIFIER_LOOTBOX_DESCRIPTION);
                    json.addProperty("color", colorName);
                    json.addProperty("modifierRarity", lootboxRarity.toUpperCase());
                    json.add("rewards", rewards);
                    properties.put(name, Map.entry(json, LootboxItem.class));
                }
            }

            return properties;
        };
    }

}
