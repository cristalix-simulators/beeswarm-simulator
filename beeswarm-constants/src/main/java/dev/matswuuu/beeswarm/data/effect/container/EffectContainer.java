package dev.matswuuu.beeswarm.data.effect.container;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.util.TypableObject;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public class EffectContainer implements Stative, TypableObject {

    private static final Map<String, Class<? extends EffectContainer>> TYPE_MAP = new HashMap<>();

    UUID id = UUID.randomUUID();
    String effectId;
    String localizedName;
    String texture;
    Map<String, Stat> buffs = Collections.emptyMap();
    double duration;
    boolean isRestoringDuration;
    boolean shouldBeSaved;
    boolean tickable = true;

    @NonFinal
    long start;
    @NonFinal
    long end;

    static {
        TYPE_MAP.put("default", EffectContainer.class);
        TYPE_MAP.put("stackable", StackableEffectContainer.class);
        TYPE_MAP.put("field", FieldEffectContainer.class);
    }

    public static String getType(Class<?> effectClass) {
        return TYPE_MAP.entrySet().stream()
                .filter(e -> e.getValue().equals(effectClass))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("No effect for %s", effectClass)))
                .getKey();
    }

    public static Class<? extends EffectContainer> getType(String type) {
        return TYPE_MAP.get(type);
    }

    @Override
    public Map<String, Stat> getStats() {
        return buffs;
    }

    public void resetTime() {
        start = System.currentTimeMillis();
        end = (long) (start + duration);
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= end;
    }

    @Override
    public Class<?> getObjectClass(String objectType) {
        return getType(objectType);
    }

    @Override
    public String getObjectType(Class<?> objectClass) {
        return getType(objectClass);
    }

    @Override
    public String getClassifier() {
        return "default";
    }

}
