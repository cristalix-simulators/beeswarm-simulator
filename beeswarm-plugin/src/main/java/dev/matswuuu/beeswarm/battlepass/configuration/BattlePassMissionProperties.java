package dev.matswuuu.beeswarm.battlepass.configuration;

import dev.matswuuu.beeswarm.battlepass.BattlePassUpdatePeriod;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;

public record BattlePassMissionProperties(QuestRequirement type,
                                          int experienceReward,
                                          BattlePassUpdatePeriod updatePeriod,
                                          String key,
                                          long required) {

}
