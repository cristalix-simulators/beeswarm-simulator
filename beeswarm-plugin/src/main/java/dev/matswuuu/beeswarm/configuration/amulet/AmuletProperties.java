package dev.matswuuu.beeswarm.configuration.amulet;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties("beeswarm")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletProperties {

    Collection<AmuletDefinition> amulet;

    public Map<String, AmuletDefinition> getAmuletMap() {
        return amulet.stream()
                .collect(Collectors.toMap(AmuletDefinition::getName, amulet -> amulet));
    }

}