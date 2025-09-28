package dev.matswuuu.beeswarm.glossary.payload.bee;

import dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData;
import lombok.Value;

import java.util.LinkedHashMap;

@Value
public class GlossaryBeePageLoadPayload  {

    LinkedHashMap<String, BeeTypeData> beeTypeMap;

}
