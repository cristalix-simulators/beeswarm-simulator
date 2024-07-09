package org.matswuuu.item;

import dev.matswuuu.initializer.PropertiesReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ItemConfiguration {

    @Bean
    public List<AbstractItem> itemList(PropertiesReader propertiesReader) {
        var json = propertiesReader.getJsonObject();
        var items = json.get("item").getAsJsonObject();

    }

}
