package dev.matswuuu.beeswarm.payload.glossary;

import dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData;
import lombok.Value;

import java.util.LinkedHashMap;

@Value
public class GlossaryBeePageLoadPayload  {

    String pageName;
    LinkedHashMap<String, BeeTypeData> beeTypeMap;

}
