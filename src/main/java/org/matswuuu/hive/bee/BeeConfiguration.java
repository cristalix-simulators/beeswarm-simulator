package org.matswuuu.hive.bee;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.apache.commons.collections4.list.TreeList;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Configuration
@ConfigurationProperties("hive")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeConfiguration {

    List<BeeType> beeTypes;
    Map<Integer, Long> bondPerLevel;

    @Bean
    public List<BeeType> beeTypes() {
        return beeTypes;
    }

    @Bean
    public TreeMap<Long, Integer> bondPerLevel() {
        return bondPerLevel.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getValue,
                        Map.Entry::getKey,
                        Math::addExact,
                        TreeMap::new)
                );
    }

}
