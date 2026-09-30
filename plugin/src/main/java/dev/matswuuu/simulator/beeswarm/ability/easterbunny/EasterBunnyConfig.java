package dev.matswuuu.simulator.beeswarm.ability.easterbunny;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.easter-bunny} prefix: {@link EasterBunnyAbility} and
 * nothing else. One of the eighteen per-kind config beans; {@link AbilityConfig} says why there is
 * one per kind rather than one bean holding every entry.
 *
 * <p>One entry, and the only prefix whose stat references are not reachable through
 * {@code buffs} — {@link EasterBunnyAbility.Bunny} holds its own {@code Map<String, Stat>}, so
 * {@code ConfigResourcesTest}'s collector has to walk a list of beans to find the six. A bunny
 * record holding two bare doubles would have bound, validated, granted nothing, and left the guard
 * looking at zero references for this prefix — which is why it is listed in the
 * stat-referencing prefixes <em>and</em> why the guard fails a listed prefix it finds nothing in.
 */
@Data
public class EasterBunnyConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "easter-bunny";

    @NotEmpty
    private List<@Valid @NotNull EasterBunnyAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
