package org.matswuuu.item.shopitem;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.shopitem.armor.ArmorItem;
import org.matswuuu.item.shopitem.sprinkler.Sprinkler;
import org.matswuuu.item.shopitem.tool.Tool;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
//@ConfigurationProperties(prefix = "item.base")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShopItemConfiguration {

    List<ArmorItem> armorItemList;
    List<Sprinkler> sprinklerList;
    List<Tool> toolList;

    @Bean
    public List<ArmorItem> armorItemList() {
        return armorItemList;
    }

    @Bean
    public List<Sprinkler> sprinklerList() {
        return sprinklerList;
    }

    @Bean
    public List<Tool> toolList() {
        return toolList;
    }

}
