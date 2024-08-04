package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.item.craftable.CraftableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoostItem extends CraftableItem implements UsableItem, Effect {

    Map<Stats, Double> buffs;
    double duration;
    Set<String> unusable;

    public BoostItem(String name, Map<String, Integer> cost, Map<Stats, Double> buffs,
                     double duration, Set<String> unusable) {
        super(name, cost);
        this.buffs = buffs;
        this.duration = duration;
        this.unusable = unusable;
        this.characteristics = buffs.entrySet().stream()
                .map(e -> I18n.of("beeswarm.buff", e.getKey().getName(), Utils.formatNumber(e.getValue() * 100)))
                .toList();
    }

    @Override
    public String getEffectId() {
        return name;
    }

    @Override
    public String getTexture() {
        return name;
    }

}
