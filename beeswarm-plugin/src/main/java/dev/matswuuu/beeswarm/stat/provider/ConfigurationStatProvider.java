package dev.matswuuu.beeswarm.stat.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.data.stat.Stat;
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

    private static final String[] PATH = {"beeswarm", "stat", "values"};

    ObjectMapper objectMapper;
    PropertiesReader propertiesReader;

    @SneakyThrows
    @Override
    public Collection<Stat> getStats() {
        var collection = new ArrayList<Stat>();
        for (var json : propertiesReader.getJsonArray(PATH)) {
            var obj = json.getAsJsonObject();
            var type = Stat.TYPE_MAP.get(obj.get("type").getAsString());
            var stat = (Stat) objectMapper.readValue(obj.toString(), type);
            collection.add(stat);
        }
        return collection;
    }

}
