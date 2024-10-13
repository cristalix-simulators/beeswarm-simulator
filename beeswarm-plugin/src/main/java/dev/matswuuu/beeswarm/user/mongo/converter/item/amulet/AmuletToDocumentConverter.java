package dev.matswuuu.beeswarm.user.mongo.converter.item.amulet;

import dev.matswuuu.beeswarm.item.amulet.Amulet;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@WritingConverter
@Component
public class AmuletToDocumentConverter implements Converter<Amulet, Document> {

    @Override
    public Document convert(Amulet source) {
        var document = new Document();
        document.put("name", source.getName());
        document.put("amuletType", source.getAmuletType());

        var buffsDocument = new Document();
        for (var entry : source.getBuffs().entrySet())
            buffsDocument.put(entry.getKey().name(), entry.getValue().doubleValue());
        document.put("buffs", buffsDocument);

        return document;
    }

}
