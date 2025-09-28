package dev.matswuuu.beeswarm.user.mongo.converter.item;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.Modifiable;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;

import java.util.HashMap;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DocumentToAbstractItemConverter implements Converter<Document, AbstractItem> {

    ItemService itemService;
    ItemModifierService itemModifierService;

    @SneakyThrows
    private ItemModifier getModifier(Document document) {
        var name = document.getString("name");
        var id = document.getString("id");
        var level = document.getInteger("level");

        var stats = new HashMap<String, Stat>();
        for (var e : document.get("stats", Document.class).entrySet()) {
            var statName = e.getKey();
            var d = (Document) e.getValue();
            var clazz = Stat.TYPE_MAP.get(d.getString("type"));
            var stat = (Stat) clazz.getDeclaredConstructor().newInstance();
            stat.setName(statName);
            stat.setValue(d.getDouble("value").floatValue());

            stats.put(statName, stat);
        }

        var modifier = (StatItemModifier) itemModifierService.createBaseModifier(id, name);
        modifier.setLevel(level);
        modifier.setStats(stats);
        return modifier;
    }

    @Override
    public AbstractItem convert(Document source) {
        var name = source.getString("name");

        long amount;
        try {
            amount = source.get("amount", 1L);
        } catch (Exception e) {
            amount = source.getInteger("amount");
        }

        if (source.containsKey("data")) {
            var data = source.get("data", Document.class);
            return getModifier(data);
        }

        var item = itemService.deserializeItem(name).setAmount(amount);
        if (source.containsKey("modifiers")) {
            var modifiers = new HashMap<Integer, ItemModifier>();
            for (var e : source.get("modifiers", Document.class).entrySet()) {
                modifiers.put(Integer.valueOf(e.getKey()), getModifier((Document) e.getValue()));
            }
            ((EquipableItem) item).setModifiers(modifiers);
        }

        return item;
    }

}
