package dev.matswuuu.beeswarm.bee.configuration;

import dev.matswuuu.beeswarm.data.entity.bee.BeeRarity;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Set;

@ConfigurationProperties("beeswarm.bee")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeConfiguration {

    Set<BeeRarity> eggReturnable;
    Set<BeeRarity> treatGiftable;
    int treatGiftAmount;
    int favouriteTreatMultiplier;

    List<BeeType> beeTypes;

    @Bean
    public List<BeeType> beeTypes() {
        return beeTypes;
    }

}
