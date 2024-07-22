package dev.matswuuu.beeswarm.hive.bee.ability;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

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
