package org.matswuuu.hive.bee.token;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class Ability {
    final String name;
    final AbilityType type;
    final double duration;

    public enum AbilityType {
        ATTACK,
        POLLEN,
        OTHER
    }
}
