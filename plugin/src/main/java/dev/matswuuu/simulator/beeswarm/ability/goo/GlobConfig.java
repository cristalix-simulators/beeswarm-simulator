package dev.matswuuu.simulator.beeswarm.ability.goo;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.glob} prefix: {@link Glob} and nothing else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry, so {@code @NotEmpty} is exactly right: an empty list means the file lost the glob
 * rather than that the game has none.
 */
@Data
public class GlobConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "glob";

    @NotEmpty
    private List<@Valid @NotNull Glob> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
