package dev.matswuuu.beeswarm.battlepass.data;

import dev.matswuuu.beeswarm.battlepass.BattlePassRequirementType;

import java.util.Map;

public class BattlePassMissionData {

    BattlePassRequirementType type;
    int experience;
    Map<String, Map<String, Long>> requirements;
    long startTime = System.currentTimeMillis();
    Map<String, Map<String, Long>> completedRequirements;

}
