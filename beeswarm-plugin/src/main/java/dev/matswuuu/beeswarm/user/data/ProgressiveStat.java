package dev.matswuuu.beeswarm.user.data;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProgressiveStat extends PercentageStat {

    List<Float> numbers = new ArrayList<>();

    public ProgressiveStat(String name, float value) {
        super(name, value);
    }

    @Override
    public void sum(float value) {
        if (value < 0) numbers.remove(value);
        else numbers.add(value);

        var total = 0F;
        for (int i = 0; i < numbers.size(); i++) {
            total += numbers.get(i) / (i + 0.05F);
        }

        this.value = total;
    }

}
