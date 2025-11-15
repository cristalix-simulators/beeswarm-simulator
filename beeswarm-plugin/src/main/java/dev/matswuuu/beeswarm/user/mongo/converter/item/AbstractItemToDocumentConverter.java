package dev.matswuuu.beeswarm.user.mongo.converter.item;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.modifier.Modifiable;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.data.stat.Stat;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@WritingConverter
@Component
public class AbstractItemToDocumentConverter implements Converter<AbstractItem, Document> {

    private Object getModifierDocument(StatItemModifier modifier) {
        var document = new Document();
        document.put("name", modifier.getName());
        document.put("id", modifier.getId());
        document.put("level", modifier.getLevel());

        var stats = new HashMap<String, Document>();
        for (var e : modifier.getOriginalStats().entrySet()) {
            var statName = e.getKey();
            var stat = e.getValue();
            var d = new Document();
            d.put("type", Stat.getType(stat.getClass()));
            d.put("value", stat.getValue());
            stats.put(statName, d);
        }
        document.put("stats", stats);
        return document;
    }

    @Override
    public Document convert(AbstractItem source) {
        var document = new Document();
        document.put("name", source.getName());
        document.put("amount", source.getAmount());

        if (source instanceof StatItemModifier statItemModifier) {
            document.put("data", getModifierDocument(statItemModifier));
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
