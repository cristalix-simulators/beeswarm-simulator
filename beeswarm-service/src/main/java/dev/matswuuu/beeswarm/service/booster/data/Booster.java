package dev.matswuuu.beeswarm.service.booster.data;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;
import java.util.UUID;

@Jacksonized
@Builder
@Value
public class Booster {

    String name;
    UUID buyer;
    long duration;
    Map<String, Double> buffs;

}
