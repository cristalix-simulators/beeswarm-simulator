package dev.matswuuu.simulator.beeswarm.ability.vicious;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.shooting-spike} prefix: {@link ShootingSpike} and nothing
 * else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>The second of the two {@code vicious} entries. It carries five numbers rather than three and
 * the extra two ({@code spikes}, {@code slowDuration}) are the ones that make it a different
 * ability.
 */
@Data
public class ShootingSpikeConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "shooting-spike";

    @NotEmpty
    private List<@Valid @NotNull ShootingSpike> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
