package dev.matswuuu.simulator.beeswarm.ability.bearmorph;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.bear-morph} prefix: {@link BearMorphAbility} and nothing
 * else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>Five entries — one per bear — from the monolith's {@code bearMorph.yml}, which is also the
 * file that declared the bare {@code hive.bee.abilities} key the migration tool could not split.
 * This prefix is the split. It is the only ability whose buffs were declared as {@code multiplier}
 * rather than {@code value}; see {@link
 * dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility}.
 */
@Data
public class BearMorphConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "bear-morph";

    @NotEmpty
    private List<@Valid @NotNull BearMorphAbility> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
