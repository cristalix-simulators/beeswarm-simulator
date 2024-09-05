package dev.matswuuu.beeswarm.user.mongo.converter.item.amulet;

import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.amulet.Amulet;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.utils.ItemUtil;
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
            buffsDocument.put(entry.getKey().name(), entry.getValue());
        document.put("buffs", buffsDocument);

        return document;
    }

}
