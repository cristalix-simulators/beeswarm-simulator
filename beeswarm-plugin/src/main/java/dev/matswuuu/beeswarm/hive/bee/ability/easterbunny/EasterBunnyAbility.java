package dev.matswuuu.beeswarm.hive.bee.ability.easterbunny;

import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.entity.Rabbit;

import java.util.Collection;
import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EasterBunnyAbility extends AbstractAbility {

    Collection<Bunny> bunnies;
    double radius;
    long lifetime;
    long lifetimePerLevel;

    public record Bunny(Rabbit.Type type, Map<String, Stat> buffs) {

    }

}
