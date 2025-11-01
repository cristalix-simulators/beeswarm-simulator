package dev.matswuuu.beeswarm.util.range;

import dev.matswuuu.beeswarm.data.stat.CountableStat;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.ProgressiveStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class StatRange {

    String type;
    String name;
    FloatRange range;

    public Stat getStat() {
        val clazz = Stat.TYPE_MAP.get(type);

        Stat stat;
        if (clazz == CountableStat.class) {
            stat = new CountableStat();
        } else if (clazz == PercentageStat.class) {
            stat = new PercentageStat();
        } else if (clazz == ProgressiveStat.class) {
            stat = new ProgressiveStat();
        } else {
            throw new IllegalArgumentException(String.format("Unknown Stat type: %s", type));
        }

        stat.setName(name);
        stat.setValue(range.getRandom());
        return stat;
    }

    public StatRange getMultiplied(float multiplier) {
        val copy = new StatRange();
        copy.setType(type);
        copy.setName(name);
        copy.setRange(range.getMultiplied(multiplier));
        return copy;
    }

}
