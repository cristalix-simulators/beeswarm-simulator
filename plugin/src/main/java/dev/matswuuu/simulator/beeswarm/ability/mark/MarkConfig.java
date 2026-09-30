package dev.matswuuu.simulator.beeswarm.ability.mark;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.pollen-mark} prefix: {@link Mark} and nothing else. One of
 * the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry, and the only ability whose name is not its kind: {@code pollen-mark} is the
 * ability, {@code mark} is the class and the prefix. The monolith's file was {@code mark.yml}
 * declaring {@code hive.bee.abilities.pollen-mark}, and the prefix keeps the file's name so the
 * reserved prefix the migration tool emitted still lines up.
 */
@Data
public class MarkConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "pollen-mark";

    @NotEmpty
    private List<@Valid @NotNull Mark> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
