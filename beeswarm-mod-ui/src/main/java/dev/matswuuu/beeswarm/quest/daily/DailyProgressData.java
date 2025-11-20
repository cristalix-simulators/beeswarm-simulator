package dev.matswuuu.beeswarm.quest.daily;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class DailyProgressData {

    // Collection of rewards' xp requirements
    Set<Integer> claimedRewards = new HashSet<>();
    Map<String, Integer> progressMap = new HashMap<>();

}
