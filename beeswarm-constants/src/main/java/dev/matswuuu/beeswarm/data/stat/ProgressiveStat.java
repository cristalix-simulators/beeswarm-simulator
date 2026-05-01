package dev.matswuuu.beeswarm.data.stat;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@NoArgsConstructor
public class ProgressiveStat extends PercentageStat {

    private static final float MAX = 1;
    private static final float MULTIPLIER = 1.3F;

    List<Float> numbers = new ArrayList<>();

    public ProgressiveStat(String name, float value) {
        super(name, value);
    }

    @Override
    public Stat copy() {
        val stat = new ProgressiveStat(name, value);
        stat.setMultiplier(multiplier);
        copyLimitsTo(stat);
        stat.numbers.addAll(numbers);
        return stat;
    }

    @Override
    public void sum(float value) {
        if (value < 0) numbers.remove(Math.abs(value));
        else numbers.add(value);

        var sum = 0F;
        for (var n : numbers) sum += n;
        this.value = MAX * (sum / (1F + MULTIPLIER * sum));
    }

}
