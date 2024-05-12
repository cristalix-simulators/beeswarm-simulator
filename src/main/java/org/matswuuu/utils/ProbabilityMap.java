package org.matswuuu.utils;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProbabilityMap<T> {

    NavigableMap<Integer, T> objects = new TreeMap<>();
    Random random = new Random();

    @NonFinal
    int sum;

    private ProbabilityMap(Iterable<Pair<Integer, T>> entries) {
        for (val e : entries) {
            objects.put(sum, e.getSecond());
            sum += e.getFirst();
        }
    }

    public T get() {
        val index = random.nextInt(sum) + 1;
        val view = objects.headMap(index);

        if (view.isEmpty()) return objects.higherEntry(0).getValue();
        else return view.get(view.lastKey());
    }

    public int size() {
        return objects.size();
    }

    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public static class Builder<T> {

        List<Pair<Integer, T>> entries = new ArrayList<>();

        public Builder<T> put(int probability, T object) {
            if ((probability < 0) || (probability > 100))
                throw new IllegalArgumentException("Probability must be between 0 and 100");

            entries.add(new Pair<>(probability, object));
            return this;
        }

        public ProbabilityMap<T> build() {
            return new ProbabilityMap<>(entries);
        }

    }

}
