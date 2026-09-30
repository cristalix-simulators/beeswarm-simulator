package dev.matswuuu.simulator.beeswarm.ability.tokenlink;

import dev.matswuuu.simulator.beeswarm.ability.AbilityConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * The {@code simulator.beeswarm.ability.token-link} prefix: {@link TokenLink} and nothing else.
 * One of the
 * eighteen per-kind config beans; {@link AbilityConfig} says why there is one per kind rather than
 * one bean holding every entry.
 *
 * <p>One entry, and it carries no numbers at all: the monolith's {@code TokenLink} is an empty
 * subclass of {@code AbstractAbility}.
 */
@Data
public class TokenLinkConfig implements AbilityConfig {

    /** The prefix's last segment. See {@link AbilityConfig#kind()}. */
    public static final String KIND = "token-link";

    @NotEmpty
    private List<@Valid @NotNull TokenLink> abilities = List.of();

    @Override
    public String kind() {
        return KIND;
    }
}
