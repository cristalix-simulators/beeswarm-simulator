package dev.matswuuu.beeswarm.utils;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.function.BiFunction;

@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@Data
public class Pair<K, V> { // todo: replace with Map.Entry

    K first;
    V second;

    public void merge(V value, BiFunction<? super V, ? super V, ? extends V> function) {
        second = function.apply(second, value);
    }

}