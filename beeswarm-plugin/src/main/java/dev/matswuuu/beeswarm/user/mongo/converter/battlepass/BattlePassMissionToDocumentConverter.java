package dev.matswuuu.beeswarm.user.mongo.converter.battlepass;

import dev.matswuuu.beeswarm.battlepass.data.BattlePassMissionData;
import dev.matswuuu.beeswarm.bee.data.Bee;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@WritingConverter
@Component
public class BattlePassMissionToDocumentConverter implements Converter<BattlePassMissionData, Document> {

    @Override
    public Document convert(@NotNull BattlePassMissionData source) {
        var document = new Document();
        document.put("type", source.getType().name());
        document.put("key", source.getKey());
        document.put("updatePeriod", source.getUpdatePeriod());
        document.put("progress", source.getProgress());
        document.put("canGetReward", source.isCanGetReward());
        return document;
    }

}
