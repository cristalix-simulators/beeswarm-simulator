package dev.matswuuu.simulator.beeswarm.ability.vicious;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.impale} prefix: {@link Impale} and nothing else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One of two {@code vicious} entries; the sibling is {@link
 * dev.matswuuu.simulator.beeswarm.ability.vicious.ShootingSpikeConfig}. Both declare {@code type:
 * ATTACK} and both read {@code damagePercent}/{@code minDamage}/{@code maxDamage} out of the same
 * listener, which is why they are one monolith file and two here.
 */
@Data
public class ImpaleConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "impale";

    @NotEmpty
    private List<@Valid @NotNull Impale> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
