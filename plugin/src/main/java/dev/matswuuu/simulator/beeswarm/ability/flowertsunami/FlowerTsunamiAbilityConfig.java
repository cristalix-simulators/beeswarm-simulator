package dev.matswuuu.simulator.beeswarm.ability.flowertsunami;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.flower-tsunami} prefix: {@link FlowerTsunamiAbility} and
 * nothing else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry, the only ability with four {@code double} fields and two derived methods.
 */
@Data
public class FlowerTsunamiAbilityConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "flower-tsunami";

    @NotEmpty
    private List<@Valid @NotNull FlowerTsunamiAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
