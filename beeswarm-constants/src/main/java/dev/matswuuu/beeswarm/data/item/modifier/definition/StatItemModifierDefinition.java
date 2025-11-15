package dev.matswuuu.beeswarm.data.item.modifier.definition;

import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.util.range.IntRange;
import dev.matswuuu.beeswarm.util.range.StatRange;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public class StatItemModifierDefinition extends ItemModifierDefinition {

    IntRange amount;
    Set<StatRange> stats;

    @Override
    public ItemModifier createBaseModifier(String name) {
        val statModifier = new StatItemModifier();
        statModifier.setName(name);
        statModifier.setTexture(this.name);
        statModifier.setId(String.format("%s-%s", this.name, rarity.name().toLowerCase()));
        statModifier.setRarity(rarity);
//        statModifier.setTargetType(type);
        statModifier.setPassives(passives);
        return statModifier;
    }

    @Override
    public ItemModifier createModifier(String name) {
        val statModifier = (StatItemModifier) createBaseModifier(name);

        // Stats
        val amount = this.amount.getRandom();
        val stats = new ArrayList<>(this.stats);
        Collections.shuffle(stats);

        val statMap = new HashMap<String, Stat>();
        var i = 0;
        for (val range : stats) {
            if (i++ == amount) break;
            var stat = range.getStat();
            statMap.put(stat.getName(), stat);
        }
        statModifier.setOriginalStats(statMap);

        return statModifier;
    }

}
