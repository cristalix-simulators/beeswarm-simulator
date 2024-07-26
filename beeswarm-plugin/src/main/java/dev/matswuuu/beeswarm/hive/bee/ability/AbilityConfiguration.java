package dev.matswuuu.beeswarm.hive.bee.ability;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.hive.bee.ability.beamstorm.BeamStorm;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.stream.Collectors;

@Configuration
public class AbilityConfiguration {

//    List<? extends AbstractAbility> abilities;
//
//    @Bean
//    public Map<String, AbstractAbility> abilityMap() {
//        return abilities.stream().collect(Collectors.toMap(AbstractToken::getName, a -> a));
//    }

    @Autowired
    public void a(PropertiesReader propertiesReader) {
        var a = propertiesReader.getJsonElement("hive.bee.abilities.beamStorm");
        System.out.println(a);
        System.out.println(new Gson().fromJson(a, BeamStorm.class));
    }

}
