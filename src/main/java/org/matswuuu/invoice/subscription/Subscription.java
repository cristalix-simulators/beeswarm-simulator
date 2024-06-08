package org.matswuuu.invoice.subscription;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.PassiveAbility;
import org.matswuuu.user.Stats;

import java.util.Map;


@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class Subscription implements PassiveAbility {

    String name;
    String localizedName;
    ItemStack texture;

    @Override
    public Map<Stats, Double> getBuffs() {
        return Map.of();
    }

}
