package org.matswuuu.utils;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.checkerframework.checker.units.qual.A;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@Data
public class Pair<K, V> {
    K first;
    V second;

     public V merge(V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
         return remappingFunction.apply(second, value);
    }
}