package dev.matswuuu.beeswarm.item.modifier.configuration;

import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.data.item.modifier.definition.ItemModifierDefinition;
import dev.matswuuu.beeswarm.data.item.modifier.definition.StatItemModifierDefinition;
import dev.matswuuu.beeswarm.util.range.StatRange;
import dev.matswuuu.beeswarm.util.range.IntRange;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Validated
@ConfigurationProperties("beeswarm.item.modifier")
@Configuration
@Data
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemModifierConfiguration {

    Map<ModifierRarity, Map<String, Long>> upgradeItems;
    Map<ModifierRarity, Long> upgradeHoney;
    Map<ModifierRarity, Map<String, Integer>> changeReward;

    // Runtime-generated
    double amountMultiplier;
    List<String> colors;
    List<String> gems;
    Map<String, Set<PassiveAbility>> passives;
    float rarityMultiplier;
    Map<String, Set<StatRange>> stats;

    // Special modifiers (start, donate)
    Map<String, StatItemModifierDefinition> statModifiers;

    @PostConstruct
    public void init() {
        var rarities = ModifierRarity.values();
        for (var color : colors) {
            var modifierPassives = passives.getOrDefault(color, Collections.emptySet());

            for (var gem : gems) {
                for (var i = 0; i < rarities.length; i++) {
                    var rarity = rarities[i];
                    var name = "%s-%s".formatted(color, gem);
                    var multiplier = 1 + rarityMultiplier * i;
                    var modifierStats = stats.getOrDefault(color, Collections.emptySet()).stream()
                            .map(range -> range.getMultiplied(multiplier))
                            .collect(Collectors.toSet());

                    var definition = new StatItemModifierDefinition();
                    definition.setName(name);
                    definition.setTexture("%s-%s".formatted(gem, color));
                    definition.setRarity(rarity);
                    if (i >= ModifierRarity.EPIC.ordinal()) {
                        definition.setPassives(modifierPassives);
                    }
                    definition.setAmount(new IntRange((int) (modifierStats.size() * amountMultiplier), modifierStats.size()));
                    definition.setStats(modifierStats);

                    var fullName = "%s-%s-%s".formatted(color, gem, rarity.name().toLowerCase());
                    statModifiers.put(fullName, definition);
                }
            }
        }

        log.info("Created {} modifiers properties", colors.size() * gems.size() * rarities.length);
    }

    public ItemModifierDefinition getDefinition(String id) {
        return statModifiers.get(id);
    }

}
