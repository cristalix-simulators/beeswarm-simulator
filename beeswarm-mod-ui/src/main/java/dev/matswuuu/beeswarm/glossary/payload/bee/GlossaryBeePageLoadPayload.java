package dev.matswuuu.beeswarm.glossary.payload.bee;

import dev.matswuuu.beeswarm.data.bee.BeeTypeData;
import lombok.Value;

import java.util.LinkedHashMap;
import java.util.Map;

@Value
public class GlossaryBeePageLoadPayload  {

    LinkedHashMap<String, BeeTypeData> beeTypeMap;

}
