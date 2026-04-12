package dev.matswuuu.beeswarm.user.mongo.converter.item;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.Timestamped;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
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

import javax.print.Doc;
import java.util.HashMap;
import java.util.Map;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DocumentToAbstractItemConverter implements Converter<Document, AbstractItem> {

    ItemService itemService;
    ItemModifierService itemModifierService;

    @SneakyThrows
    private Map<String, Stat> getStats(Document document) {
        var stats = new HashMap<String, Stat>();
        for (var e : document.get("stats", Document.class).entrySet()) {
            var statName = e.getKey();
            var d = (Document) e.getValue();
            var clazz = Stat.TYPE_MAP.get(d.getString("type"));
            var stat = (Stat) clazz.getDeclaredConstructor().newInstance();
            stat.setName(statName);
            stat.setValue(d.get("value", Number.class).floatValue());
            stat.setMultiplier(d.get("multiplier", Number.class).floatValue());
            stats.put(statName, stat);
        }
        return stats;
    }

    private ItemModifier getModifier(Document document) {
        var name = document.getString("name");
        var id = document.getString("id");
        var level = document.getInteger("level");
        var stats = getStats(document);

        var modifier = (StatItemModifier) itemModifierService.createBaseModifier(id, name);
        modifier.setLevel(level);
        modifier.setOriginalStats(stats);
        return modifier;
    }

    private Amulet getAmulet(Document document) {
        var name = document.getString("name");
        var id = document.getString("id");
        var level = document.getInteger("level");
        var stats = getStats(document);

        var amulet = (Amulet) itemService.deserializeItem(id);
        amulet.setName(name);
        amulet.setId(id);
        amulet.setLevel(level);
        amulet.setOriginalStats(stats);
        return amulet;
    }

    @Override
    public AbstractItem convert(Document source) {
        var name = source.getString("name");
        var amount = source.containsKey("amount") ? source.get("amount", Number.class).longValue() : 1;
        if (amount > AbstractItem.MAX) {
            amount = 1L;
        }

        AbstractItem item;
        if (source.containsKey("data")) {
            var data = source.get("data", Document.class);
            item = getModifier(data);
        } else if (source.containsKey("data2")) {
            var data = source.get("data2", Document.class);
            item = getAmulet(data);
        } else {
            item = itemService.deserializeItem(name).setAmount(amount);
            if (source.containsKey("modifiers")) {
                var modifiers = new HashMap<Integer, ItemModifier>();
                for (var e : source.get("modifiers", Document.class).entrySet()) {
                    modifiers.put(Integer.valueOf(e.getKey()), getModifier((Document) e.getValue()));
                }
                ((EquipableItem) item).setModifiers(modifiers);
            }
        }

        if (item instanceof Timestamped timestamped) {
            var timeCreated = source.get("timeCreated", System.currentTimeMillis());
            timestamped.setTimeCreated(timeCreated);
        }

        return item;
    }

}
