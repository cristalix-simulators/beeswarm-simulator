package dev.matswuuu.simulator.beeswarm.ability.water;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.water} prefix: {@link WaterAbility} and nothing else. One
 * of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry. {@code duration: 10000} is the monolith's own number in the wrong unit; see {@link
 * WaterAbility}.
 */
@Data
public class WaterAbilityConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "water";

    @NotEmpty
    private List<@Valid @NotNull WaterAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
