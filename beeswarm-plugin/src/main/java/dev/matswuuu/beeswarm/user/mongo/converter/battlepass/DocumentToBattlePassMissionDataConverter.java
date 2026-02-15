package dev.matswuuu.beeswarm.user.mongo.converter.battlepass;

import dev.matswuuu.beeswarm.battlepass.BattlePassService;
import dev.matswuuu.beeswarm.battlepass.BattlePassUpdatePeriod;
import dev.matswuuu.beeswarm.battlepass.data.BattlePassMissionData;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DocumentToBattlePassMissionDataConverter implements Converter<Document, BattlePassMission> {

    BattlePassService battlePassService;

    @Override
    public BattlePassMission convert(@NotNull Document source) {
        var type = QuestRequirement.valueOf(source.getString("type"));
        var key = source.getString("key");
        var updatePeriod = BattlePassUpdatePeriod.valueOf(source.getString("updatePeriod"));
        var progress = source.get("progress", Number.class).longValue();
        var canGetReward = source.getBoolean("canGetReward");

        var data = new BattlePassMissionData();
        data.setType(type)
                .setKey(key)
                .setUpdatePeriod(updatePeriod)
                .setProgress(progress)
                .setCanGetReward(canGetReward);

        return battlePassService.updateMission(data);
    }

}
