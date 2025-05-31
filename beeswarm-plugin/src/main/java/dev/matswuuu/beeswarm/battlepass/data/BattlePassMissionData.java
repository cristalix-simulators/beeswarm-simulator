package dev.matswuuu.beeswarm.battlepass.data;

import com.google.gson.annotations.Expose;
import dev.matswuuu.beeswarm.battlepass.BattlePassUpdatePeriod;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassMissionProperties;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.NumberFormatter;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassMissionData extends BattlePassMission {

    @Expose
    QuestRequirement type;
    @Expose
    String key;
    @Expose
    BattlePassUpdatePeriod updatePeriod;

    public static BattlePassMission of(BattlePassMissionProperties properties) {
        return new BattlePassMissionData()
                .setType(properties.type())
                .setKey(properties.key())
                .setUpdatePeriod(properties.updatePeriod())
                .setExperienceReward(properties.experienceReward())
                .setRequired(properties.required());
    }

    private void updateText() {
        if (key == null) return;
        var template = type.getBattlePassTemplate();
        var required = NumberFormatter.formatNumber(getRequired());
        var localized = type.getLocalizedName(key);
        var text = I18n.of(template, required, localized);
        setText(text);
    }

    public BattlePassMissionData setType(QuestRequirement type) {
        this.type = type;
        updateText();
        return this;
    }

    public BattlePassMissionData setKey(String key) {
        this.key = key;
        updateText();
        return this;
    }

    @Override
    public BattlePassMission setRequired(long required) {
        super.setRequired(required);
        updateText();
        return this;
    }

}
