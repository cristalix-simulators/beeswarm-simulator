package dev.matswuuu.beeswarm.user.data;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProgressiveStat extends PercentageStat {

    List<Float> numbers = new ArrayList<>();

    public ProgressiveStat(String name, float value, int index) {
        super(name, value, index);
    }

    @Override
    public void sum(float value) {
        if (value < 0) numbers.remove(Math.abs(value));
        else numbers.add(value);
        numbers.sort(Float::compare);

        var total = 0F;
        for (var i = 0; i < numbers.size(); i++) {
            total += numbers.get(i) / (i + 1.05F);
        }

        this.value = total;
    }

}
