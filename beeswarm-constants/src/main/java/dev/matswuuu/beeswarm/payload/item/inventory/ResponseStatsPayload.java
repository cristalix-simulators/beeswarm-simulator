package dev.matswuuu.beeswarm.payload.item.inventory;

import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.Value;

import java.util.LinkedHashMap;
import java.util.Map;

@Value
public class ResponseStatsPayload {

    Map<String, Float> minValues;
    Map<String, Float> maxValues;
    LinkedHashMap<String, Stat> statMap;

}
