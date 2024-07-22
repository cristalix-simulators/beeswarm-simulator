package dev.matswuuu.beeswarm.user.mongo.converter.amulet;

import dev.matswuuu.beeswarm.item.amulet.Amulet;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class DocumentToAmuletConverter implements Converter<Document, Amulet> {
    
    @Override
    public Amulet convert(Document source) {
        return null;

    }

}
