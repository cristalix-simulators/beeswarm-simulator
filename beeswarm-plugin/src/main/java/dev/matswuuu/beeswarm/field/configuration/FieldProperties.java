package dev.matswuuu.beeswarm.field.configuration;

import dev.matswuuu.beeswarm.field.Field;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties(prefix = "beeswarm.field")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FieldProperties {

    Collection<Field> fields;

    public Map<String, Field> getFields() {
        return fields.stream().collect(Collectors.toMap(Field::getName, v -> v));
    }

}
