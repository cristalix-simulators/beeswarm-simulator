package dev.matswuuu.beeswarm.payload.glossary;

import dev.matswuuu.beeswarm.data.item.amulet.AmuletDefinitionData;
import lombok.Value;

import java.util.LinkedHashMap;

@Value
public class GlossaryAmuletPageLoadPayload {

    String pageName;
    LinkedHashMap<String, AmuletDefinitionData> amuletMap;

}
