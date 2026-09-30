package dev.matswuuu.simulator.beeswarm.ability.bomb;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.bomb} prefix: {@link Bomb} and nothing else. One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>Six entries — two tiers across three colours — and the only ability whose payload reaches
 * outside the stat system, through the {@link dev.matswuuu.simulator.beeswarm.field.FieldColor}
 * its {@code color:} field names.
 */
@Data
public class BombConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "bomb";

    @NotEmpty
    private List<@Valid @NotNull Bomb> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
