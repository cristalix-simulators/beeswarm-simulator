package dev.matswuuu.beeswarm.payload.inventory.stats;

import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.Value;

import java.util.LinkedHashMap;
import java.util.Map;

@Value
public class ResponseStatsPayload {

    LinkedHashMap<String, Stat> statMap;

}
