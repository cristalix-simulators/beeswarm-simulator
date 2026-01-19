package dev.matswuuu.beeswarm.data.item.equipable;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.Modifiable;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.*;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@ToString(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class EquipableItem extends AbstractItem
        implements Equipable, Stative, Modifiable {

    public static final int PASSIVE_COUNT = 6;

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

        val modifiersList = modifiers.values().stream()
                .map(ItemModifier::getLocalizedName)
                .collect(Collectors.toList());
        modifiersList.add(0, I18N.BEESWARM_ITEM_TOOLTIP_MODIFIERS);

        val passivesList = getPassiveAbilities().stream()
                .map(PassiveAbility::getLocalizedName)
                .collect(Collectors.toList());
        passivesList.add(0, I18N.BEESWARM_ITEM_TOOLTIP_PASSIVES);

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
                        stat.setValue(stat.multipliedValue() + buff.multipliedValue());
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
        return getAllPassiveAbilities().entrySet().stream()
                .filter(e -> e.getValue() >= PASSIVE_COUNT)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

    public Map<PassiveAbility, Integer> getAllPassiveAbilities() {
        val countMap = new HashMap<PassiveAbility, Integer>();
        for (val modifier : modifiers.values()) {
            for (val passive : modifier.getPassives()) {
                countMap.merge(passive, 1, Integer::sum);
            }
        }
        return countMap;
    }

}
