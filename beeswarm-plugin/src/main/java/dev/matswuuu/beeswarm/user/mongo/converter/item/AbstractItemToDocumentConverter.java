package dev.matswuuu.beeswarm.user.mongo.converter.item;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@WritingConverter
@Component
public class AbstractItemToDocumentConverter implements Converter<AbstractItem, Document> {

    @Override
    public Document convert(AbstractItem source) {
        var document = new Document();
        document.put("name", source.getName());
        if (!(source instanceof AbstractShopItem)) document.put("amount", source.getAmount());
        return document;
    }

}
