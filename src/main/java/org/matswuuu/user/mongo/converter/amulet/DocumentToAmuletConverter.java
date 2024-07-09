package org.matswuuu.user.mongo.converter.amulet;

import org.bson.Document;
import org.matswuuu.item.amulet.Amulet;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@Component
public class DocumentToAmuletConverter implements Converter<Document, Amulet> {
    
    @Override
    public Amulet convert(Document source) {
        return null;

    }

}
