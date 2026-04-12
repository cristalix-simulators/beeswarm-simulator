package dev.matswuuu.beeswarm.user.mongo.converter.item;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.Timestamped;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.modifier.Modifiable;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.data.stat.Stat;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@WritingConverter
@Component
public class AbstractItemToDocumentConverter implements Converter<AbstractItem, Document> {

    private Map<String, Document> getStatsDocument(Map<String, Stat> stats) {
        var s = new HashMap<String, Document>();
        for (var e : stats.entrySet()) {
            var statName = e.getKey();
            var stat = e.getValue();
            var d = new Document();
            d.put("type", Stat.getType(stat.getClass()));
            d.put("value", stat.getValue());
            d.put("multiplier", stat.getMultiplier());
            s.put(statName, d);
        }
        return s;
    }

    private Document getModifierDocument(StatItemModifier modifier) {
        var document = new Document();
        document.put("name", modifier.getName());
        document.put("id", modifier.getId());
        document.put("level", modifier.getLevel());
        document.put("stats", getStatsDocument(modifier.getOriginalStats()));
        return document;
    }

    private Document getAmuletDocument(Amulet amulet) {
        var document = new Document();
        document.put("name", amulet.getName());
        document.put("id", amulet.getId());
        document.put("level", amulet.getLevel());
        document.put("stats", getStatsDocument(amulet.getOriginalStats()));
        return document;
    }

    @Override
    public Document convert(AbstractItem source) {
        var document = new Document();
        document.put("name", source.getName());
        document.put("amount", source.getAmount());

        if (source instanceof Timestamped timestamped) {
            document.put("timeCreated", timestamped.getTimeCreated());
        }
        if (source instanceof StatItemModifier statItemModifier) {
            document.put("data", getModifierDocument(statItemModifier));
        }
        if (source instanceof Amulet amulet) {
            document.put("data2", getAmuletDocument(amulet));
        }

        if (source instanceof Modifiable modifiable) {
            var modifiers = modifiable.getModifiers();

            var d = new Document();
            for (var e : modifiers.entrySet()) {
                d.put(String.valueOf(e.getKey()), getModifierDocument((StatItemModifier) e.getValue()));
            }
            document.put("modifiers", d);
        }

        return document;
    }

}
