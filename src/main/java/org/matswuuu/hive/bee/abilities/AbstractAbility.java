package org.matswuuu.hive.bee.abilities;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.token.AbstractToken;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractAbility extends AbstractToken {

    String localizedName;
    AbilityType type;
    double duration;

    public AbstractAbility(String name, ItemStack texture, String localizedName, AbilityType type, double duration) {
        super(name, texture);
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
