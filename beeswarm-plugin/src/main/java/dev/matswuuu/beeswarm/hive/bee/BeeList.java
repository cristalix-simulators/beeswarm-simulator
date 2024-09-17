package dev.matswuuu.beeswarm.hive.bee;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeList extends ArrayList<Bee> {

    @Transient
    Set<String> appliedGiftedBonus  = new HashSet<>();

    public void addGiftedBonus(Bee bee) {
        appliedGiftedBonus.add(bee.getBeeType().getName());
    }

    public void removeGiftedBonus(Bee bee) {
        appliedGiftedBonus.remove(bee.getBeeType().getName());
    }

    public boolean isGiftedBonusApplied(Bee bee) {
        return appliedGiftedBonus.contains(bee.getBeeType().getName());
    }

}
