package dev.matswuuu.simulator.beeswarm.ability.heartwave;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.heart-wave} prefix: {@link HeartWaveAbility} and nothing
 * else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry, and it is the only ability whose two numbers are used as a divisor and a
 * multiplier rather than as amounts.
 */
@Data
public class HeartWaveAbilityConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "heart-wave";

    @NotEmpty
    private List<@Valid @NotNull HeartWaveAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
