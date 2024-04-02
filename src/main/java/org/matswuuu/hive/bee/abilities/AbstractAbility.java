package org.matswuuu.hive.bee.abilities;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.apache.logging.log4j.core.util.UuidUtil;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.token.AbstractToken;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractAbility extends AbstractToken {
    String localizedName;
    AbilityType type;
    double duration;

    @Setter
    @NonFinal
    UUID beeUuid;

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
