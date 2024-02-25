package org.matswuuu.hive.bee.token;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.val;
import org.bukkit.Location;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;

public abstract class AbstractBoost extends Ability implements Boost {
    private final HashMap<Stats, Double> stat;
    private final int max;

    protected String texture = getClass().getSimpleName().toLowerCase();

    protected AbstractBoost(String name, AbilityType type, int duration,
                            HashMap<Stats, Double> stat, int max) {
        super(name, type, duration);
        this.stat = stat;
        this.max = max;
    }

    public AbstractBoost(BoostType boost) {
        this(boost.getName(), boost.getType(), boost.getDuration(),
                boost.getStat(), boost.getMax());

        texture = boost.name().toLowerCase();
    }

    @Override
    public void activate(User user, Bee bee, Location loc) {
        Boost.super.activate(user);
    }

    @Getter
    @AllArgsConstructor
    public enum BoostType  {
        WHITE_BOOST("Белый буст", AbilityType.POLLEN, 15, new HashMap<Stats, Double>() {{
            put(Stats.WHITE_POLLEN, 0.2);
        }}, 10),
        RED_BOOST("Красный буст", AbilityType.POLLEN, 15, new HashMap<Stats, Double>() {{
            put(Stats.RED_POLLEN, 0.2);
        }}, 10),
        BLUE_BOOST("Синий буст", AbilityType.POLLEN, 15, new HashMap<Stats, Double>() {{
            put(Stats.BLUE_POLLEN, 0.2);
        }}, 10),
        HASTE("Скорость", AbilityType.OTHER, 20, new HashMap<Stats, Double>() {{
            put(Stats.MOVE_SPEED, 0.2);
        }}, 10),
        FOCUS("Критический шанс", AbilityType.OTHER, 20, new HashMap<Stats, Double>() {{
            put(Stats.CRITICAL_CHANCE, 0.03);
        }}, 10),
        RAGE("Ярость", AbilityType.ATTACK, 45, new HashMap<Stats, Double>() {{
            put(Stats.BEE_ATTACK, 0.5);
        }}, 3),
        MELODY("Критическая мощь", AbilityType.OTHER, 30, new HashMap<Stats, Double>() {{
            put(Stats.CRITICAL_POWER, 1.0);
        }}, 1),
        INSPIRE("Усиление", AbilityType.POLLEN, 5,new HashMap<Stats, Double>() {{
            put(Stats.POLLEN, 1.0);
        }}, 50),
        ;

        private final String name;
        private final AbilityType type;
        private final int duration;
        private final HashMap<Stats, Double> stat;
        private final int max;
    }
}
