package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeList extends ArrayList<Bee> {

    @Transient
    Set<String> appliedGiftedBonus  = new HashSet<>();
    @Transient
    Map<UUID, AbstractAbility> abilities = new HashMap<>();

    public void addGiftedBonus(Bee bee) {
        appliedGiftedBonus.add(bee.getBeeType().getName());
    }

    public void removeGiftedBonus(Bee bee) {
        appliedGiftedBonus.remove(bee.getBeeType().getName());
    }

    public boolean isGiftedBonusApplied(Bee bee) {
        return appliedGiftedBonus.contains(bee.getBeeType().getName());
    }

    public void addAbility(AbstractAbility ability) {
        abilities.put(ability.getId(), ability);
    }

    public void removeAbility(AbstractAbility ability) {
        abilities.remove(ability.getId());
    }

    public AbstractAbility getAbility(UUID tokenUuid) {
        return abilities.get(tokenUuid);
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

}
