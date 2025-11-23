package dev.matswuuu.beeswarm.payload.hive.jelly;

import lombok.Value;

@Value
public class UseJellyPayload {

    int beeIndex;
    String itemName;
    int amount;
    JellyUsageSettings settings;

}
