package dev.matswuuu.beeswarm.payload.item;

import lombok.Value;

import java.util.Map;

@Value
public class UseItemsPayload {

    Map<String, Integer> itemMap;

}
