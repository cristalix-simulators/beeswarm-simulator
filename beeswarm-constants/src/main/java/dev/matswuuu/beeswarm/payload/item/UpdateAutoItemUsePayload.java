package dev.matswuuu.beeswarm.payload.item;

import lombok.Value;

import java.util.Map;
import java.util.Set;

@Value
public class UpdateAutoItemUsePayload {

    Set<String> removedItems;

}
