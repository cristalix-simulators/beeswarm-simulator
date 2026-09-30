package dev.matswuuu.simulator.beeswarm.ability.beamstorm;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.beam-storm} prefix: {@link BeamStorm} and nothing else.
 * One of the eighteen per-kind beans; {@link AbilityConfig} says why there is one per kind.
 *
 * <p>Not {@code @NotEmpty}-tolerant: the monolith shipped one {@code beam-storm} entry and the
 * prefix is reserved, so an empty list means the YAML lost its only ability.
 */
@Data
public class BeamStormConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "beam-storm";

    @NotEmpty
    private List<@Valid @NotNull BeamStorm> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
