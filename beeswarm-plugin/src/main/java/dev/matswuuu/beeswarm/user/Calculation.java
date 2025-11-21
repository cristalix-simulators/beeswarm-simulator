package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.*;
import java.util.function.Function;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class Calculation {

    Function<FlowerBlock, Double> function = _ -> 0D;
    Map<String, Float> stats = Collections.emptyMap();
    Collection<String> instantStats = Collections.emptyList();
    int flowerDecrease = 1;

    public Calculation setInstantStats(Collection<String> instantStats) {
        this.instantStats = instantStats;
        return this;
    }

    public Calculation setInstantStats(String... instantStats) {
        return setInstantStats(Arrays.asList(instantStats));
    }

}
