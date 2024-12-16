package dev.matswuuu.beeswarm.field;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties(prefix = "field")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FieldConfiguration {

    List<Field> fields;

    @Bean
    public Map<String, Field> fields(Collection<FieldConfigurator> configurators) {
        for (var field : fields) {

        }

        return fields.stream().collect(Collectors.toMap(Field::getName, f -> f));
    }

}
