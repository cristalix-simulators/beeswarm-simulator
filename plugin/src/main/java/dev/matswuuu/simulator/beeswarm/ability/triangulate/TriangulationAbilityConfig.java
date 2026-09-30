package dev.matswuuu.simulator.beeswarm.ability.triangulate;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.triangulation} prefix: {@link TriangulationAbility} and
 * nothing else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry. Granted to no bee type in {@code beeType.yml}; see {@link TriangulationAbility}.
 */
@Data
public class TriangulationAbilityConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "triangulation";

    @NotEmpty
    private List<@Valid @NotNull TriangulationAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
