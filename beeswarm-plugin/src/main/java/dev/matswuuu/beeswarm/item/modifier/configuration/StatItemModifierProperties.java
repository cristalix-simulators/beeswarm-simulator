package dev.matswuuu.beeswarm.item.modifier.configuration;

import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.utils.StatRange;
import dev.matswuuu.beeswarm.util.number.IntRange;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;

import java.util.*;

@Validated
@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public class StatItemModifierProperties extends ItemModifierProperties<StatItemModifier> {

    @NotNull
    IntRange amount;
    @NotEmpty
    Set<StatRange> stats;

    @Override
    public StatItemModifier createBaseModifier(String name) {
        var statModifier = new StatItemModifier();
        statModifier.setName(name);
        statModifier.setTexture(this.name);
        statModifier.setId("%s-%s".formatted(this.name, rarity.name().toLowerCase()));
        statModifier.setRarity(rarity);
//        statModifier.setTargetType(type);
        statModifier.setPassives(passives);
        return statModifier;
    }

    @Override
    public StatItemModifier createModifier(String name) {
        var statModifier = createBaseModifier(name);

        // Stats
        var amount = this.amount.random();
        var stats = new ArrayList<>(this.stats);
        Collections.shuffle(stats);

        var statMap = new HashMap<String, Stat>();
        var i = 0;
        for (var range : stats) {
            if (i++ == amount) break;
            var stat = range.getStat();
            statMap.put(stat.getName(), stat);
        }
        statModifier.setStats(statMap);

        return statModifier;
    }

}
