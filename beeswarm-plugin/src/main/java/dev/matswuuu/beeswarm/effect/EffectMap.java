package dev.matswuuu.beeswarm.effect;

import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Transient;

import java.util.*;
import java.util.stream.Collectors;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectMap {

    @Transient
    Map<String, Map<UUID, EffectContainer>> dirtyEffects = new HashMap<>();
    Map<String, Map<UUID, EffectContainer>> effects;

    @PersistenceCreator
    public EffectMap(Map<String, Map<UUID, EffectContainer>> effects) {
        this.effects = effects;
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

    public void put(EffectContainer effectContainer) {
        var effectId = effectContainer.getEffectId();
        dirtyEffects.computeIfAbsent(effectId, _ -> new HashMap<>()).put(effectContainer.getId(), effectContainer);
        if (effectContainer.isShouldBeSaved()) {
            effects.computeIfAbsent(effectId, _ -> new HashMap<>()).put(effectContainer.getId(), effectContainer);;
        }
    }

    @NotNull
    public Collection<EffectContainer> get(String effectId) {
        return dirtyEffects.getOrDefault(effectId, new HashMap<>()).values();
    }

    public boolean remove(EffectContainer effectContainer) {
        var effectId = effectContainer.getEffectId();

        if (effects.containsKey(effectId)) {
            var set = effects.get(effectId);
            set.remove(effectContainer.getId());
            if (set.isEmpty()) effects.remove(effectId);
        }

        var set = dirtyEffects.get(effectId);
        var removed = false;
        if (set != null) {
            removed = set.remove(effectContainer.getId()) != null;
            if (set.isEmpty()) dirtyEffects.remove(effectId);
        }
        return removed;
    }

    @NotNull
    public Set<String> keySet() {
        return dirtyEffects.keySet();
    }

    @NotNull
    public Collection<EffectContainer> values() {
        return dirtyEffects.values().stream()
                .flatMap(map -> map.values().stream())
                .toList();
    }

    @NotNull
    public Set<Map.Entry<String, EffectContainer>> entrySet() {
        return dirtyEffects.entrySet().stream()
                .flatMap(e -> e.getValue().values().stream()
                        .map(v -> Map.entry(e.getKey(), v)))
                .collect(Collectors.toSet());
    }

    public Set<Map.Entry<String, EffectContainer>> entrySet(Class<? extends EffectContainer> containerClass) {
        var set = new HashSet<>(entrySet());
        set.removeIf(e -> !containerClass.isInstance(e.getValue()));
        return set;
    }

}
