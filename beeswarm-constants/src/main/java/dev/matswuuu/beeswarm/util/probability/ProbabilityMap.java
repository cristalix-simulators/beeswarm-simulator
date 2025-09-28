package dev.matswuuu.beeswarm.util.probability;

import lombok.AccessLevel;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.var;

import java.util.*;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProbabilityMap<T> {

    NavigableMap<Double, T> objects = new TreeMap<>();
    double sum;

    public ProbabilityMap() {

    }

    @SuppressWarnings("unchecked")
    public ProbabilityMap(Collection<? extends Probable> entries) {
        for (var e : entries) {
            var probability = e.getProbability();
            if (probability > 0) {
                objects.put(sum, (T) e);
                sum += probability;
            }
        }
    }

    public ProbabilityMap(Map<T, Double> map) {
        for (var e : map.entrySet()) {
            var probability = e.getValue();
            if (probability > 0) {
                objects.put(sum, e.getKey());
                sum += probability;
            }
        }
    }

    public T get() {
        var index = new Random().nextDouble(0, sum);
        var view = objects.headMap(index);

        if (view.isEmpty()) return objects.higherEntry(0D).getValue();
        else return view.get(view.lastKey());
    }

    // increase chance to get rarer object based on amount of smth (e.g. items)
    public T get(long amount) {
        var probabilityMapBuilder = new Builder<T>();
        for (var e : objects.entrySet())
            probabilityMapBuilder.put((double) amount / (100 / e.getKey()), e.getValue());
        
        return probabilityMapBuilder.build().get();
    }

    // increase chance of specific object based on amount of smth (e.g. items)
    public T get(int amount, T requiredObject) {
        var entry = objects.entrySet().stream()
                .filter(e -> e.getValue().equals(requiredObject))
                .findFirst()
                .orElseThrow(IllegalStateException::new);

        return amount >= 100 / entry.getKey() ? entry.getValue() : get();
    }

    public int size() {
        return objects.size();
    }

    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public static class Builder<T> {

        Map<T, Double> objects = new HashMap<>();

        public Builder<T> put(double probability, T object) {
            objects.put(object, probability);
            return this;
        }

        public ProbabilityMap<T> build() {
            return new ProbabilityMap<>(objects);
        }

    }

}
