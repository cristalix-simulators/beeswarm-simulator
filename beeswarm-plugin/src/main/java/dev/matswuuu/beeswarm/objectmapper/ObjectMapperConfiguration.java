package dev.matswuuu.beeswarm.objectmapper;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.InjectableValues;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ResolvableType;

@Configuration
public class ObjectMapperConfiguration {

    @Bean
    public ObjectMapper objectMapper(FieldService fieldService,
                                     GameWorldService gameWorldService) {
        var objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        var injectableValues = new InjectableValues.Std()
                .addValue("fieldService", fieldService)
                .addValue("gameWorldService", gameWorldService);
        objectMapper.setInjectableValues(injectableValues);

        return objectMapper;
    }

}
