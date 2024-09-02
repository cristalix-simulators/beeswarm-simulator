package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectMap {

    Map<String, Set<EffectContainer>> effects = new HashMap<>();

    public int size() {
        return effects.size();
    }

    public boolean isEmpty() {
        return effects.isEmpty();
    }

    public boolean containsKey(String key) {
        return effects.containsKey(key);
    }

    public Set<EffectContainer> get(String key) {
        return effects.get(key);
    }

    public void put(String key, EffectContainer value) {
        effects.compute(key, (_, v) -> v == null ? new HashSet<>() : v).add(value);
    }

    public void remove(String key) {
        effects.remove(key);
    }

    @NotNull
    public Set<String> keySet() {
        return effects.keySet();
    }

    @NotNull
    public Collection<EffectContainer> values() {
        return effects.values().stream().flatMap(Collection::stream).toList();
    }

    @NotNull
    public Set<Map.Entry<String, EffectContainer>> entrySet() {
        return effects.entrySet().stream()
                .flatMap(e -> e.getValue().stream()
                        .map(v -> Map.entry(e.getKey(), v)))
                .collect(Collectors.toSet());
    }

    public Set<Map.Entry<String, EffectContainer>> entrySet(Class<? extends EffectContainer> containerClass) {
        var set = new HashSet<>(entrySet());
        set.removeIf(e -> !containerClass.isInstance(e.getValue()));
        return set;
    }

    public Set<EffectContainer> getEffects(String effectId) {
        return effects.get(effectId);
    }

}
