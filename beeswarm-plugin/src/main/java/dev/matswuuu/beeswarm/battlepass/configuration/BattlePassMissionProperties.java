package dev.matswuuu.beeswarm.battlepass.configuration;

import dev.matswuuu.beeswarm.battlepass.BattlePassRequirementType;

import java.time.Duration;
import java.util.Map;

public record BattlePassMissionProperties(BattlePassRequirementType type,
                                          int experience,
                                          Duration updateTime,
                                          Map<String, Map<String, Long>> requirements) {

}
