package org.matswuuu.hive.bee.token;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractBoost extends Ability {
    Map<Stats, Double> buffs;
    int max;

    protected AbstractBoost(String name, AbilityType type, double duration,
                            Map<Stats, Double> buffs, int max) {
        super(name, type, duration);
        this.buffs = buffs;
        this.max = max;
    }
}
