package org.matswuuu.hive.bee.ability;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang.ClassUtils;
import org.matswuuu.hive.bee.ability.beamstorm.BeamStorm;
import org.matswuuu.token.AbstractToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@Setter(onMethod = @__(@Autowired))
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AbilityConfiguration {

//    List<? extends AbstractAbility> abilities;
//
//    @Bean
//    public Map<String, AbstractAbility> abilityMap() {
//        return abilities.stream().collect(Collectors.toMap(AbstractToken::getName, a -> a));
//    }

}
