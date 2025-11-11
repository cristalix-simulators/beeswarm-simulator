package dev.matswuuu.beeswarm.payload.phenomenon;

import lombok.Value;

import java.time.Duration;

@Value
public class PhenomenonStartPayload {

    String phenomenonId;
    String localizedName;
    String texture;
    String description;
    long startTime;
    long endTime;

}
