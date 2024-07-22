package dev.matswuuu.beeswarm.invoice.subscription;

import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;

import java.util.Map;


@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class Subscription implements PassiveAbility {

    String name;
    String localizedName;
    ItemStack texture;
    Map<Stats, Double> buffs = Map.of();

}
