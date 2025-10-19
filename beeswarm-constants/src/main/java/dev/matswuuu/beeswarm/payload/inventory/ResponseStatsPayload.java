package dev.matswuuu.beeswarm.payload.inventory;

import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.Value;

import java.util.LinkedHashMap;

@Value
public class ResponseStatsPayload {

    LinkedHashMap<String, Stat> statMap;

}
