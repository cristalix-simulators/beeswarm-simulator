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

    private static final float MULTIPLIER = 1.05F;

    List<Float> numbers = new ArrayList<>();

    public ProgressiveStat(String name, float value) {
        super(name, value);
    }

    @Override
    public Stat copy() {
        val stat = new ProgressiveStat(name, value);
        stat.numbers.addAll(numbers);
        return stat;
    }

    @Override
    public void sum(float value) {
        if (value < 0) numbers.remove(Math.abs(value));
        else numbers.add(value);

        var max = 1F;
        for (val e : numbers) {
            max *= (1 - e);
        }
        this.value = 1 - max;

//        numbers.sort(Float::compare);
//
//        var total = 0F;
//        for (var i = 0; i < numbers.size(); i++) {
//            total += numbers.get(i) / (i + MULTIPLIER);
//        }
//
//        this.value = total;
    }

}
