package dev.matswuuu.beeswarm.bee.data;

import dev.matswuuu.beeswarm.utils.WrapperList;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeList extends WrapperList<Bee> {

    @Transient
    final Collection<String> appliedGiftedBonus = new HashSet<>();

    @Setter
    @Getter
    Map<String, Boolean> discoveredBeesMap = new HashMap<>();

    public void addDiscoveredBee(String beeName, boolean gifted) {
        if (!discoveredBeesMap.containsKey(beeName) || gifted) {
            discoveredBeesMap.put(beeName, gifted);
        }
    }

    public void addGiftedBonus(Bee bee) {
        appliedGiftedBonus.add(bee.getBeeType().getName());
    }

    public int getDiscoveredBees() {
        return discoveredBeesMap.size();
    }

    public void removeGiftedBonus(Bee bee) {
        appliedGiftedBonus.remove(bee.getBeeType().getName());
    }

    public boolean isGiftedBonusApplied(Bee bee) {
        return appliedGiftedBonus.contains(bee.getBeeType().getName());
    }

    public List<Bee> getNotNullBees() {
        return stream().filter(Objects::nonNull).toList();
    }

    public List<Bee> getBees(String typeName) {
        return stream()
                .filter(b -> (b != null) && b.getBeeType().getName().equals(typeName))
                .toList();
    }

    public Bee getUniqueBee(String name) {
        var bees = getBees(name);
        return bees.isEmpty() ? null : bees.getFirst();
    }

    public int getAmount() {
        return getNotNullBees().size();
    }

    public double getAverageLevel() {
        return stream()
                .filter(Objects::nonNull)
                .mapToInt(Bee::getLevel)
                .average()
                .orElse(0);
    }

}
