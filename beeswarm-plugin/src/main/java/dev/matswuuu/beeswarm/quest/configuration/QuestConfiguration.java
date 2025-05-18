package dev.matswuuu.beeswarm.quest.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import dev.matswuuu.sprukkit.util.MapCleaner;
import lombok.AccessLevel;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuestConfiguration {

    Map<String, QuestGiver> givers = new HashMap<>();

    @SneakyThrows
    @Autowired
    public void setGivers(PropertiesReader propertiesReader, ObjectMapper objectMapper) {
        var reader = objectMapper.readerFor(QuestGiver.class);
        var json = propertiesReader.getJsonArray("beeswarm.quest.giver");
        for (var v : json) {
            var giver = reader.<QuestGiver>readValue(v.toString());
            givers.put(giver.getQuestKey(), giver);
        }
    }

}
