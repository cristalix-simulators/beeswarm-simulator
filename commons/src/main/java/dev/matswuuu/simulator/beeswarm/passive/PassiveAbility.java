package dev.matswuuu.simulator.beeswarm.passive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.TypeRegistry;
import dev.matswuuu.simulator.visual.display.Display;
import lombok.Data;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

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
    @SerializedName("description")
    private String description;
    @SerializedName("display")
    private Display display;
    @SerializedName("cooldown")
    private Duration cooldown = Duration.ZERO;

    /**
     * @return lines describing the ability's own properties, shown below its description
     */
    public List<String> getExtraDescription() {
        return Collections.emptyList();
    }

}
