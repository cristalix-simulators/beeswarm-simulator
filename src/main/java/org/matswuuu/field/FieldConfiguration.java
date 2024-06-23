package org.matswuuu.field;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@ConfigurationProperties(prefix = "field")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FieldConfiguration {

    List<Field> fields;

    @Bean
    public Map<String, Field> getFields() {
        return fields.stream().collect(Collectors.toMap(Field::getName, f -> f));
    }

}
