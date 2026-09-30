package dev.matswuuu.simulator.beeswarm.ability.soul;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.soul-ascender} prefix: {@link SoulAscenderAbility} and
 * nothing else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry, and it is empty apart from {@code type} — see {@link SoulAscenderAbility} for why
 * the monolith shipped one anyway.
 */
@Data
public class SoulAscenderAbilityConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "soul-ascender";

    @NotEmpty
    private List<@Valid @NotNull SoulAscenderAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
