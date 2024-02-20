package org.matswuuu.hive.bee.token;

import lombok.AllArgsConstructor;
import lombok.Getter;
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

    protected String texture;

    protected Boost(String name, AbilityType type, int duration,
                 Stats stat, double percent, int max) {
        super(name, type, duration);
        this.stat = stat;
        this.percent = percent;
        this.max = max;
    }

    public Boost(BoostType boost) {
        super(boost.getName(), boost.getType(), boost.getDuration());
        this.stat = boost.getStat();
        this.percent = boost.getPercent();
        this.max = boost.getMax();

        texture = boost.getClass().getSimpleName().toLowerCase();
    }

    @Override
    public void activate(User user, Bee bee, Location loc) {
        val effects = user.getEffects();
        effects.computeIfPresent(getClass(), (k, v) -> v.update(user));
        effects.computeIfAbsent(getClass(), k ->
                new Effect(stat, percent, duration, max).update(user));

        new ModTransfer()
                .writeString(texture)
                .writeInt(effects.get(getClass()).getAmount())
                .writeDouble(duration)
                .send("beeswarm:add_effect", user.getPlayer());
    }

    @Getter
    @AllArgsConstructor
    public enum BoostType  {
        WHITE_BOOST("Белый буст", AbilityType.POLLEN, 15, Stats.WHITE_POLLEN, 0.2, 10),
        RED_BOOST("Красный буст", AbilityType.POLLEN, 15, Stats.RED_POLLEN, 0.2, 10),
        BLUE_BOOST("Синий буст", AbilityType.POLLEN, 15, Stats.BLUE_POLLEN, 0.2, 10),
        HASTE("Скорость", AbilityType.OTHER, 20, Stats.MOVE_SPEED, 0.2, 10),
        FOCUS("Критический шанс", AbilityType.OTHER, 20, Stats.CRITICAL_CHANCE, 0.03, 10),
        RAGE("Ярость", AbilityType.ATTACK, 45, Stats.BEE_ATTACK, 0.5, 3),
        MELODY("Критическая мощь", AbilityType.OTHER, 30, Stats.CRITICAL_POWER, 1, 1),
        INSPIRE("Усиление", AbilityType.POLLEN, 5, Stats.POLLEN, 1, 50),
        ;

        private final String name;
        private final AbilityType type;
        private final int duration;
        private final Stats stat;
        private final double percent;
        private final int max;
    }
}
