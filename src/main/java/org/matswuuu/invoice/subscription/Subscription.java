package org.matswuuu.invoice.subscription;

import com.google.gson.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.units.qual.A;
import org.matswuuu.item.PassiveAbility;
import org.matswuuu.user.Stats;

import java.lang.reflect.Type;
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
