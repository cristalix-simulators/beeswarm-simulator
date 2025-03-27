package dev.matswuuu.beeswarm.stat.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.stat.data.Stat;
import dev.matswuuu.beeswarm.utils.ClassProperties;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ConfigurationStatProvider implements StatProvider {

    private static final String[] PATH = {"beeswarm", "stats"};

    ObjectMapper objectMapper;
    PropertiesReader propertiesReader;

    @SneakyThrows
    @Override
    public Collection<Stat> getStats() {
        var collection = new ArrayList<Stat>();
        for (var json : propertiesReader.getJsonArray(PATH)) {
            var properties = new ClassProperties(json);
            var stat = (Stat) objectMapper.readValue(
                    properties.toString(), properties.getClazz());
            collection.add(stat);
        }
        return collection;
    }

}
