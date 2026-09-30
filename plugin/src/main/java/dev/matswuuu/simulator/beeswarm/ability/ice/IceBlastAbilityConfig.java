package dev.matswuuu.simulator.beeswarm.ability.ice;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.ice-blast} prefix: {@link IceBlastAbility} and nothing
 * else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry. Declared by the monolith and granted to <em>no</em> bee type; see {@link
 * IceBlastAbility}.
 */
@Data
public class IceBlastAbilityConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "ice-blast";

    @NotEmpty
    private List<@Valid @NotNull IceBlastAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
