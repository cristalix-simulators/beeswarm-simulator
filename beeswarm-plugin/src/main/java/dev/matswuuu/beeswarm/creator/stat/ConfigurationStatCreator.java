package dev.matswuuu.beeswarm.creator.stat;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.beeswarm.user.data.Stat;
import dev.matswuuu.beeswarm.utils.ClassProperties;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import it.unimi.dsi.fastutil.Hash;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ConfigurationStatCreator implements StatCreator {

    private static final String PATH = "stat";

    ObjectMapper objectMapper;
    PropertiesReader propertiesReader;

    @SneakyThrows
    @Override
    public Collection<Stat> createStats() {
        var collection = new HashSet<Stat>();
        for (var json : propertiesReader.getJsonArray(PATH)) {
            var properties = new ClassProperties(json);
            var stat = (Stat) objectMapper.readValue(
                    properties.toString(), properties.getClazz());
            collection.add(stat);
        }
        return collection;
    }

}
