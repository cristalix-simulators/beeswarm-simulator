package dev.matswuuu.beeswarm.glossary.payload.amulet;

import dev.matswuuu.beeswarm.data.amulet.AmuletDefinitionData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@JsonPayload
@Value
public class GlossaryAmuletPageLoadPayload {

    String pageName;
    LinkedHashMap<String, AmuletDefinitionData> amuletMap;

}
