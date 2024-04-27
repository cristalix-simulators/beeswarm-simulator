package org.matswuuu.hive.bee.abilities;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.token.AbstractToken;
import org.matswuuu.utils.Utils;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractAbility extends AbstractToken {

    String localizedName;
    AbilityType type;
    double duration;

    public AbstractAbility(String name, String localizedName, AbilityType type, double duration) {
        super(name);
        this.localizedName = localizedName;
        this.type = type;
        this.duration = duration;
    }

    public enum AbilityType {
        ATTACK,
        POLLEN,
        OTHER
    }

}
