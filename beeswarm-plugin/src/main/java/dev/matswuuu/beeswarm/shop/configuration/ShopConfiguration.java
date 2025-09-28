package dev.matswuuu.beeswarm.shop.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.shop.configurer.ShopConfigurer;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import jakarta.annotation.PostConstruct;
import lombok.SneakyThrows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class ShopConfiguration {

    @SneakyThrows
    @Bean
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Map<String, Shop<?>> shops(PropertiesReader propertiesReader,
                                      ObjectMapper objectMapper,
                                      Collection<ShopConfigurer> configurers) {
        var shops = new HashMap<String, Shop<?>>();

        for (var json : propertiesReader.getJsonArray("shop", "list")) {
            var shop = (Shop<?>) objectMapper.readValue(json.toString(), Shop.class);
            shops.put(shop.getName(), shop);

            for (var configurer : configurers) {
                if (configurer.supports(shop)) {
                    configurer.configure(shop);
                }
            }
        }

        return shops;
    }

}
