package dev.matswuuu.beeswarm.amulet.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ConfigurationProperties("beeswarm.amulet")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletConfiguration {

    List<AmuletDefinition> amulets;
    int upgradeLevelPeriod;
    double upgradePriceMultiplier;

    public Map<String, AmuletDefinition> getAmuletMap() {
        var linkedMap = new LinkedHashMap<String, AmuletDefinition>();
        for (var amuletDefinition : amulets) {
            linkedMap.put(amuletDefinition.getName(), amuletDefinition);
        }
        return linkedMap;
    }

}