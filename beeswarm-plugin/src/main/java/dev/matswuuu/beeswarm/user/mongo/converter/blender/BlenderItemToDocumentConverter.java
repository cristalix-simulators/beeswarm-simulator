package dev.matswuuu.beeswarm.user.mongo.converter.blender;

import dev.matswuuu.beeswarm.structure.blender.BlenderItem;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@WritingConverter
@Component
public class BlenderItemToDocumentConverter implements Converter<BlenderItem, Document> {

    @Override
    public Document convert(BlenderItem source) {
        return new Document(){{
            put("timeCompleted", source.getTimeCompleted());
            put("itemName", source.getItemName());
            put("amount", source.getAmount());
        }};
    }

}
