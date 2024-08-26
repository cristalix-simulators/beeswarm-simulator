package dev.matswuuu.beeswarm.shop;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.sprukkit.bootstarter.initializer.PropertiesReader;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class ShopConfiguration {

    @SneakyThrows
    @Bean
    public Map<String, AbstractShop> shops(PropertiesReader propertiesReader,
                                           ObjectMapper objectMapper) {
        var shops = new HashMap<String, AbstractShop>();
        // todo: getJsonArray, getJsonObject
        var array = propertiesReader.getJsonElement("shop", "list")
                .getAsJsonArray();

        for (var json : array) {
            var jsonObject = json.getAsJsonObject();
            var shopClass = Class.forName(jsonObject.get("class").getAsString());
            var shop = (AbstractShop) objectMapper.readValue(
                    jsonObject.toString(), shopClass);
            shops.put(shop.getName(), shop);
        }

        return shops;
    }

}
