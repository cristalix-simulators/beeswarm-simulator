package org.matswuuu.item.craftable;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.craftable.usable.boostitem.BoostItem;
import org.matswuuu.item.craftable.usable.fieldboost.dice.DiceItem;
import org.matswuuu.item.craftable.usable.fieldboost.glitter.Glitter;
import org.matswuuu.structures.booster.Booster;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
//@ConfigurationProperties(prefix = "item.base")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CraftableItemConfiguration {

    List<CraftableItem> craftableItemList;
    List<BoostItem> boostItemList;
    List<DiceItem> diceItemList;
    List<Glitter> glitterList;

    @Bean
    public List<CraftableItem> craftableItemList() {
        return craftableItemList;
    }

    @Bean
    public List<BoostItem> boostItemList() {
        return boostItemList;
    }

    @Bean
    public List<DiceItem> diceItemList() {
        return diceItemList;
    }

    @Bean
    public List<Glitter> glitterList() {
        return glitterList;
    }

}
