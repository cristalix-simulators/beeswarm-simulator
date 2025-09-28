package dev.matswuuu.beeswarm.data.item.equipable;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.PassiveAbility;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.Modifiable;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;
import java.util.stream.Collectors;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class EquipableItem extends AbstractItem
        implements Equipable, Stative, Modifiable {

    private static final int PASSIVE_COUNT = 3;

    Map<String, Stat> buffs = new HashMap<>();
    Map<Integer, ItemModifier> modifiers = new HashMap<>();
    EquipmentKey part;

    @Override
    public String getDescription() {
        return "";
    }

    @Override
    public List<List<String>> getCharacteristics() {
        val characteristics = new ArrayList<List<String>>();

        val statsList = getStatsCharacteristics();
        if (!statsList.isEmpty()) characteristics.add(statsList);

        val modifiersList = new ArrayList<String>();
        modifiersList.add(I18N.BEESWARM_ITEM_TOOLTIP_MODIFIERS);

        val passivesList = new ArrayList<String>();
        passivesList.add(I18N.BEESWARM_ITEM_TOOLTIP_PASSIVES);

        for (val modifier : modifiers.values()) {
            modifiersList.add(modifier.getLocalizedLevelName());
            for (val passive : modifier.getPassives()) {
                passivesList.add(passive.getLocalizedName());
            }
        }

        if (modifiersList.size() > 1) characteristics.add(modifiersList);
        if (passivesList.size() > 1) characteristics.add(passivesList);

        return characteristics;
    }

    @Override
    public int getItemId() {
        return getPart().getId();
    }

    @Override
    public Map<String, Stat> getStats() {
        val buffs = new LinkedHashMap<String, Stat>();
        for (val buff : this.buffs.values()) {
            buffs.put(buff.getName(), buff.copy());
        }

        for (val modifier : modifiers.values()) {
            if (modifier instanceof StatItemModifier) {
                for (val e : ((StatItemModifier) modifier).getStats().entrySet()) {
                    val statName = e.getKey();
                    val buff = e.getValue();
                    val stat = buffs.get(statName);

                    if (stat == null) {
                        buffs.put(statName, buff.copy());
                    } else {
                        stat.setValue(stat.getValue() + buff.getValue());
                    }
                }
            }
        }
        return buffs;
    }

    @Override
    public Map<Integer, ItemModifier> getModifiers() {
        return modifiers;
    }

    public Set<PassiveAbility> getPassiveAbilities() {
        val countMap = new HashMap<PassiveAbility, Integer>();
        for (val modifier : modifiers.values()) {
            for (val passive : modifier.getPassives()) {
                countMap.merge(passive, 1, Integer::sum);
            }
        }

        return countMap.entrySet().stream()
                .filter(e -> e.getValue() >= PASSIVE_COUNT)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

}
