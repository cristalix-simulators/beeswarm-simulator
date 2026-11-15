package dev.matswuuu.simulator.beeswarm.passive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.TypeRegistry;
import lombok.Data;

import java.time.Duration;

/**
 * An ability that works on its own while its owner holds it, as by wearing a piece of equipment.
 *
 * <p>Concrete abilities are told apart by their {@code type}: register each one in
 * {@link #REGISTRY} for the mod and in {@code PassiveAbilityMixin} for the plugin.
 */
@Data
public abstract class PassiveAbility {

    public static final TypeRegistry<PassiveAbility> REGISTRY = new TypeRegistry<>(PassiveAbility.class, map -> {
        map.put(GatherWalkPassiveAbility.TYPE, GatherWalkPassiveAbility.class);
        map.put(GooTrailPassiveAbility.TYPE, GooTrailPassiveAbility.class);
    });

    @SerializedName("name")
    private String name;
    @SerializedName("displayName")
    private String displayName;
    @SerializedName("cooldown")
    private Duration cooldown = Duration.ZERO;

}
