package dev.matswuuu.beeswarm.item;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.data.Currency;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.UndefinedItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.definition.ItemModifierDefinition;
import dev.matswuuu.beeswarm.data.item.modifier.definition.StatItemModifierDefinition;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.util.TypableObject;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import lombok.val;

import java.time.Duration;

@Component
public class ItemService implements Manager {

    private AbstractItem deserialize(JsonElement jsonElement, JsonDeserializationContext context) throws JsonParseException {
        val obj = jsonElement.getAsJsonObject();
        if (!obj.has("type")) return null;

        val itemType = obj.get("type").getAsString();
        val itemClass = AbstractItem.TYPE_MAP.get(itemType);
        if (itemClass == null) {
            return new UndefinedItem();
        }

        val itemJson = obj.has("item") ? obj.getAsJsonObject("item") : obj;
        return context.deserialize(itemJson, itemClass);
    }

    @Override
    public void initialize() {
        JsonUtils.customize(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(AbstractItem.class, (JsonDeserializer<AbstractItem>)
                    (jsonElement, type, context) -> deserialize(jsonElement, context));
            gsonBuilder.registerTypeAdapter(EquipableItem.class, (JsonDeserializer<EquipableItem>)
                    (jsonElement, type, context) -> (EquipableItem) deserialize(jsonElement, context));
            gsonBuilder.registerTypeAdapter(ItemModifier.class, (JsonDeserializer<ItemModifier>)
                    (jsonElement, type, context) -> (ItemModifier) deserialize(jsonElement, context));
        });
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
        JsonUtils.customize(gsonBuilder ->
                gsonBuilder.registerTypeAdapter(TypableObject.class, (JsonDeserializer<TypableObject>) (jsonElement, type, context) -> {
                    val obj = jsonElement.getAsJsonObject();
                    val classifier = obj.get("classifier").getAsString();
                    val objectType = obj.get("objectType").getAsString();

                    switch (classifier) {
                        case "item":
                            return context.deserialize(jsonElement, AbstractItem.TYPE_MAP.get(objectType));
                        case "amulet":
                            return context.deserialize(jsonElement, Amulet.class);
                        case "stat":
                            return context.deserialize(jsonElement, Stat.TYPE_MAP.get(objectType));
                        case "currency":
                            return context.deserialize(jsonElement, Currency.class);
                    }

                    throw new IllegalStateException(String.format("Unknown classifier %s", classifier));
                })
        );
        JsonUtils.customize(gsonBuilder ->
                gsonBuilder.registerTypeAdapter(AbstractReward.class, (JsonDeserializer<AbstractReward>) (jsonElement, __, context) -> {
                    val obj = jsonElement.getAsJsonObject();
                    val type = obj.get("clazz").getAsString();
                    val rewardClass = AbstractReward.TYPE_MAP.get(type);
                    return context.deserialize(obj, rewardClass);
                })
        );
        JsonUtils.customize(gsonBuilder ->
                gsonBuilder.registerTypeAdapter(ItemModifierDefinition.class, (JsonDeserializer<ItemModifierDefinition>) (jsonElement, __, context) -> {
                    val obj = jsonElement.getAsJsonObject();
                    val type = obj.get("type").getAsString();
                    switch (type) {
                        case "stat":
                            return context.deserialize(jsonElement, StatItemModifierDefinition.class);
                        default:
                            throw new IllegalStateException(String.format("Unknown type %s", type));
                    }
                })
        );
        JsonUtils.customize(gsonBuilder -> {
            val instance = gsonBuilder.create();
            gsonBuilder.registerTypeAdapter(EffectContainer.class, (JsonDeserializer<EffectContainer>) (jsonElement, typeOfT, context) -> {
                val obj = jsonElement.getAsJsonObject();
                val type = obj.get("classifier").getAsString();
                val effectClass = EffectContainer.getType(type);
                if (effectClass == EffectContainer.class) {
                    return instance.fromJson(obj, EffectContainer.class);
                }
                return context.deserialize(obj, effectClass);
            });
        });
    }

}
