package dev.matswuuu.beeswarm.user.mongo.converter.enemymob;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@WritingConverter
@Component
public class EnemyMobToDocumentConverter implements Converter<EnemyMob, Document> {

    @Override
    public Document convert(@NotNull EnemyMob source) {
        var document = new Document();
        document.put("name", source.getName());
        document.put("timeCreated", source.getTimeCreated());
        if (source.isSaveHealth()) document.put("health", source.getHealth());
        return document;
    }

}
