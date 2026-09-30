package dev.matswuuu.simulator.beeswarm.ability.boost;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.boost} prefix: {@link BoostAbility} and nothing else. One
 * of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>Nine entries, the largest single kind in the catalogue, and the only one whose nine entries
 * cover three different {@code type}s ({@code POLLEN}, {@code OTHER} and {@code ATTACK}) plus one
 * with no sound.
 */
@Data
public class BoostAbilityConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "boost";

    @NotEmpty
    private List<@Valid @NotNull BoostAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
