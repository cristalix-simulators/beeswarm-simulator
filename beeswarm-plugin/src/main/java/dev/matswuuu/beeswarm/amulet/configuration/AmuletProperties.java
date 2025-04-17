package dev.matswuuu.beeswarm.amulet.configuration;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties("beeswarm")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletProperties {

    List<AmuletDefinition> amulet;

    public Map<String, AmuletDefinition> getAmuletMap() {
        var linkedMap = new LinkedHashMap<String, AmuletDefinition>();
        for (var amuletDefinition : amulet) {
            linkedMap.put(amuletDefinition.getName(), amuletDefinition);
        }
        return linkedMap;
    }

}