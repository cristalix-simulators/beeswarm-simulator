package dev.matswuuu.beeswarm.item.modifier.configuration;

import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import jakarta.validation.constraints.NotEmpty;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

@Validated
@ConfigurationProperties("beeswarm.item.modifier")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemModifierConfiguration {

    Map<String, StatItemModifierProperties> statModifiers;

    public ItemModifierProperties<?> getProperties(String id) {
        return statModifiers.get(id);
    }

}
