package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectMap {

    @Transient
    Map<String, Set<EffectContainer>> dirtyEffects = new ConcurrentHashMap<>();
    Map<String, Set<EffectContainer>> effects;

    @PersistenceCreator
    public EffectMap(Map<String, Set<EffectContainer>> effects) {
        this.effects = Collections.synchronizedMap(effects);
        dirtyEffects.putAll(effects);
    }

    public EffectMap() {
        this(new HashMap<>());
    }

    public int size() {
        return effects.size();
    }

    public boolean isEmpty() {
        return effects.isEmpty();
    }

    public boolean containsKey(String key) {
        return effects.containsKey(key);
    }

    public void put(String effectId, EffectContainer value) {
        dirtyEffects.computeIfAbsent(effectId, _ -> new HashSet<>()).add(value);
        if (value.isShouldBeSaved()) {
            effects.computeIfAbsent(effectId, _ -> new HashSet<>()).add(value);
        }
    }

    public Set<EffectContainer> get(String effectId) {
        return dirtyEffects.get(effectId);
    }

    public void remove(EffectContainer container) {
        var effectId = container.getEffectId();

        if (effects.containsKey(effectId)) {
            var set = effects.get(effectId);
            set.remove(container);
            if (set.isEmpty()) effects.remove(effectId);
        }

        var set = dirtyEffects.get(effectId);
        set.remove(container);
        if (set.isEmpty()) dirtyEffects.remove(effectId);
    }

    @NotNull
    public Set<String> keySet() {
        return dirtyEffects.keySet();
    }

    @NotNull
    public Collection<EffectContainer> values() {
        return Set.copyOf(dirtyEffects.values()).stream()
                .flatMap(Collection::stream)
                .toList();
    }

    @NotNull
    public Set<Map.Entry<String, EffectContainer>> entrySet() {
        return Set.copyOf(dirtyEffects.entrySet()).stream()
                .flatMap(e -> e.getValue().stream()
                        .map(v -> Map.entry(e.getKey(), v)))
                .collect(Collectors.toSet());
    }

    public Set<Map.Entry<String, EffectContainer>> entrySet(Class<? extends EffectContainer> containerClass) {
        var set = new HashSet<>(entrySet());
        set.removeIf(e -> !containerClass.isInstance(e.getValue()));
        return set;
    }

}
