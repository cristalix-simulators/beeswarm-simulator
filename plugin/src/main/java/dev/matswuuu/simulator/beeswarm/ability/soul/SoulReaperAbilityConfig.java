package dev.matswuuu.simulator.beeswarm.ability.soul;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.soul-reaper} prefix: {@link SoulReaperAbility} and nothing
 * else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry, the only {@link dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility} that
 * declares neither buffs nor a cap. It is a boost by class, not by content, and this prefix
 * therefore grants nothing and is deliberately <b>not</b> in {@code ConfigResourcesTest}'s
 * stat-referencing prefixes — the guard fails a listed prefix it finds no reference in.
 */
@Data
public class SoulReaperAbilityConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "soul-reaper";

    @NotEmpty
    private List<@Valid @NotNull SoulReaperAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
