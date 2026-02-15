package dev.matswuuu.beeswarm.user.mongo.converter.blender;

import dev.matswuuu.beeswarm.data.structure.blender.BlenderItem;
import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@ReadingConverter
@Component
public class DocumentToBlenderItemConverter implements Converter<Document, BlenderItem> {

    @Override
    public BlenderItem convert(Document source) {
        return new BlenderItem(
                source.get("timeCompleted", Number.class).longValue(),
                source.getString("itemName"),
                source.get("amount", Number.class).longValue()
        );
    }

}
