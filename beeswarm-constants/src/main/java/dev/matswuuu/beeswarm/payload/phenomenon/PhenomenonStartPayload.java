package dev.matswuuu.beeswarm.payload.phenomenon;

import lombok.Value;

@Value
public class PhenomenonStartPayload {

    String phenomenonId;
    String localizedName;
    String texture;
    long startTime;
    long endTime;

}
