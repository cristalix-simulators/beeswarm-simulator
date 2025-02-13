package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.data.annotation.Transient;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeList extends ArrayList<Bee> {

    @Transient
    Collection<String> appliedGiftedBonus  = new HashSet<>();

    public void addGiftedBonus(Bee bee) {
        appliedGiftedBonus.add(bee.getBeeType().name());
    }

    public void removeGiftedBonus(Bee bee) {
        appliedGiftedBonus.remove(bee.getBeeType().name());
    }

    public boolean isGiftedBonusApplied(Bee bee) {
        return appliedGiftedBonus.contains(bee.getBeeType().name());
    }

    public List<Bee> getBees(String typeName) {
        return stream()
                .filter(b -> (b != null) && b.getBeeType().name().equals(typeName))
                .toList();
    }

    public Bee getUniqueBee(String name) {
        var bees = getBees(name);
        return bees.isEmpty() ? null : bees.getFirst();
    }

}
