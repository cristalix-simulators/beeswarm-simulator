package dev.matswuuu.beeswarm.battlepass.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class BattlePassData {

    int level;
    int experience;
    String tier;
    Map<Integer, Set<String>> claimedRewards = new HashMap<>();
    Set<BattlePassMissionData> missions = new HashSet<>();

}
