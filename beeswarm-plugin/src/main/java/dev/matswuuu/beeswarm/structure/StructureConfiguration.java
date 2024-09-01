package dev.matswuuu.beeswarm.structure;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.shop.AbstractShop;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.Struct;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class StructureConfiguration {

    @SneakyThrows
    @Bean
    public Map<String, Structure> structures(PropertiesReader propertiesReader,
                                           ObjectMapper objectMapper) {
        var structures = new HashMap<String, Structure>();

        for (var json : propertiesReader.getJsonArray("structure")) {
            var jsonObject = json.getAsJsonObject();
            var structureClass = Class.forName(jsonObject.get("class").getAsString());
            var structure = (Structure) objectMapper.readValue(
                    jsonObject.toString(), structureClass);
            structures.put(structure.getId(), structure);
        }

        return structures;
    }

}
