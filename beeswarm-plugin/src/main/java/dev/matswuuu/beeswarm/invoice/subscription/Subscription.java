package dev.matswuuu.beeswarm.invoice.subscription;

import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Subscription implements PassiveAbility {

    String name;
    String localizedName;
    ItemStack texture;

    public Subscription(String name) {
        this.name = name;
        this.localizedName = "beeswarm.donate.subscription." + name + ".localized-name";
        this.texture = Utils.getTexturedItemStack(name);
    }

    @Override
    public Map<Stats, Double> getBuffs() {
        return Map.of();
    }

}
