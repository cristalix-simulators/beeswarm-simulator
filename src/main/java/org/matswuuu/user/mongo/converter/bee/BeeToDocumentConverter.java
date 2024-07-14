package org.matswuuu.user.mongo.converter.bee;

import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.matswuuu.hive.bee.Bee;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@WritingConverter
@Component
public class BeeToDocumentConverter implements Converter<Bee, Document> {

    @Override
    public Document convert(@NotNull Bee source) {
        var document = new Document();

        document.put("beeType", source.getBeeType().getName());
        document.put("index", source.getIndex());
        document.put("bond", source.getBond());
        document.put("gifted", source.isGifted());

        return document;
    }

}
