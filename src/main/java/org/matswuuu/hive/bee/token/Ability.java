package org.matswuuu.hive.bee.token;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

@Getter
@RequiredArgsConstructor
public abstract class Ability {
    protected final String name;
    protected final AbilityType type;
    protected final int duration;

    protected final String texture = getClass().getSimpleName().toLowerCase();

    protected Stats stats;
    protected double percent;

    abstract public void activate(User user, Bee bee, Location loc);

    public enum AbilityType {
        ATTACK,
        POLLEN,
        OTHER
    }
}
