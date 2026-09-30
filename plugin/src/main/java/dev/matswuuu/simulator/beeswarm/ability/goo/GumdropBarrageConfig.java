package dev.matswuuu.simulator.beeswarm.ability.goo;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.gumdrop-barrage} prefix: {@link GumdropBarrage} and
 * nothing else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry, like {@link dev.matswuuu.simulator.beeswarm.ability.goo.GlobConfig}'s. The two
 * share the {@code goo} package because the monolith put both there — {@code Glob} is a single
 * drop and {@code GumdropBarrage} is thirteen of them — not because they share a shape: one is
 * {@code (int)} and the other {@code (int, int)}.
 */
@Data
public class GumdropBarrageConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "gumdrop-barrage";

    @NotEmpty
    private List<@Valid @NotNull GumdropBarrage> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
