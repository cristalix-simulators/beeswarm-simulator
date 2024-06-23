package org.matswuuu.item.base;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.BeeType;
import org.matswuuu.item.base.egg.CertainEgg;
import org.matswuuu.item.base.egg.Egg;
import org.matswuuu.item.base.jelly.Jelly;
import org.matswuuu.item.base.other.OtherItem;
import org.matswuuu.item.base.treat.Treat;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.i18n.I18n;

import java.util.ArrayList;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "item.base")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseItemConfiguration {

    List<Egg> eggList;
    List<Jelly> jellyList;
    List<OtherItem> otherItemList;
    List<Treat> treatList;

    @Bean
    public List<Egg> eggList() {
        return eggList;
    }

    @Bean
    public List<CertainEgg> certainEggList(List<BeeType> beeTypes) {
        return beeTypes.stream().map(type -> {
            val name = "certain_egg_" + type.getName();
            val description = I18n.of("beeswarm.item.egg.certainegg.description", type.getLocalizedName());

            return new CertainEgg(name, description, type);
        }).toList();
    }

    @Bean
    public List<Jelly> jellyList() {
        return jellyList;
    }

    @Bean
    public List<OtherItem> otherItemList() {
        return otherItemList;
    }

    @Bean
    public List<Treat> treatList() {
        return treatList;
    }

}