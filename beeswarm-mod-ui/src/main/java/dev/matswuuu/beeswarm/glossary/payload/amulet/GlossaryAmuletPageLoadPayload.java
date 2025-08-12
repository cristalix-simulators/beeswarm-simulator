package dev.matswuuu.beeswarm.glossary.payload.amulet;

import dev.matswuuu.beeswarm.data.amulet.AmuletDefinitionData;
import lombok.Value;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Value
public class GlossaryAmuletPageLoadPayload {

    String pageName;
    LinkedHashMap<String, AmuletDefinitionData> amuletMap;

}
