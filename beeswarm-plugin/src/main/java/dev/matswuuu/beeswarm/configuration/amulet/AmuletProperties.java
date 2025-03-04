package dev.matswuuu.beeswarm.configuration.amulet;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@ConfigurationProperties("beeswarm.amulet")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletProperties {

    Collection<AmuletDefinition> amulets;

    public Map<String, AmuletDefinition> getAmuletMap() {
        return amulets.stream()
                .collect(Collectors.toMap(AmuletDefinition::getName, amulet -> amulet));
    }

}