package dev.matswuuu.beeswarm.service.booster.data;

import lombok.Value;

import java.util.Map;
import java.util.UUID;

@Value
public class Booster {

    String name;
    UUID buyer;
    long duration;
    Map<String, Double> buffs;

}
