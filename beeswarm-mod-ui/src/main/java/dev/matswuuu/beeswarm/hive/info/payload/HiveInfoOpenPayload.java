package dev.matswuuu.beeswarm.hive.info.payload;

import dev.matswuuu.beeswarm.data.bee.BeeData;
import dev.matswuuu.beeswarm.data.bee.BeeTypeData;
import lombok.Value;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Value
public class HiveInfoOpenPayload {

    Map<String, BeeTypeData> beeTypeMap;
    List<BeeData> bees;
    // Not empty only when player is vip
    Set<String> discoveredBees;

}
