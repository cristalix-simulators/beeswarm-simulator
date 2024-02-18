package org.matswuuu.hive.bee.token;

import lombok.val;
import org.bukkit.Location;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

public abstract class Boost extends Ability {
    private final Stats stat;
    private final double percent;
    private final int max;

    public Boost(String name, AbilityType type, int duration,
                 Stats stat, double percent, int max) {
        super(name, type, duration);
        this.stat = stat;
        this.percent = percent;
        this.max = max;
    }

    @Override
    public void activate(User user, Bee bee, Location loc) {
        val effects = user.getEffects();
        effects.computeIfPresent(this, (k, v) -> v.update(user));
        effects.computeIfAbsent(this, k ->
                new Effect(duration, stat, percent, max).update(user));

        new ModTransfer()
                .writeString(texture)
                .writeInt(effects.get(this).getAmount())
                .writeInt(duration)
                .send("beeswarm:add_effect", user.getPlayer());
    }

    public class WhiteBoost extends Boost {
        public WhiteBoost() {
            super("Белый буст", AbilityType.POLLEN, 15, Stats.WHITE_POLLEN, 0.2, 10);
        }
    }

    public class RedBoost extends Boost {
        public RedBoost() {
            super("Красный буст", AbilityType.POLLEN, 15, Stats.RED_POLLEN, 0.2, 10);
        }
    }

    public class BlueBoost extends Boost {
        public BlueBoost() {
            super("Синий буст", AbilityType.POLLEN, 15, Stats.BLUE_POLLEN, 0.2, 10);
        }
    }

    public class Haste extends Boost {
        public Haste() {
           super("Скорость", AbilityType.OTHER, 20, Stats.MOVE_SPEED, 0.2, 10);
        }
    }

    public class Focus extends Boost {
        public Focus() {
            super("Критический шанс", AbilityType.OTHER, 20, Stats.CRITICAL_CHANCE, 0.03, 10);
        }
    }

    public class Rage extends Boost {
        public Rage() {
            super("Ярость", AbilityType.ATTACK, 45, Stats.BEE_ATTACK, 0.5, 3);
        }
    }

    public class Melody extends Boost {
        public Melody() {
            super("Критическая мощь", AbilityType.OTHER, 30, Stats.CRITICAL_POWER, 1, 1);
        }
    }

    public class Inspire extends Boost {
        public Inspire() {
            super("Усиление", AbilityType.POLLEN, 5, Stats.POLLEN, 1, 50);
        }
    }
}
