package dev.matswuuu.beeswarm.glossary.payload.bee;

import dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.LinkedHashMap;

@JsonPayload
@Value
public class GlossaryBeePageLoadPayload {

    String pageName;
    LinkedHashMap<String, BeeTypeData> beeTypeMap;

}
