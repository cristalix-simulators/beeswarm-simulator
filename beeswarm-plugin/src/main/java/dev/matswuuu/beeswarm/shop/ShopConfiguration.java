package dev.matswuuu.beeswarm.shop;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class ShopConfiguration {

    @SneakyThrows
    @Bean
    public Map<String, Shop> shops(PropertiesReader propertiesReader,
                                   ObjectMapper objectMapper) {
        var shops = new HashMap<String, Shop>();

        for (var json : propertiesReader.getJsonArray("shop", "list")) {
            var jsonObject = json.getAsJsonObject();
            var shopClass = Class.forName(jsonObject.get("class").getAsString());
            var shop = (Shop) objectMapper.readValue(
                    jsonObject.toString(), shopClass);
            shops.put(shop.getName(), shop);
        }

        return shops;
    }

}
