package dev.matswuuu.simulator.beeswarm.ability.tokenlink;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code token-link}. Ported from the monolith's
 * {@code hive.bee.ability.tokenlink.TokenLink}, which is an empty {@code AbstractAbility}
 * subclass: a name, a {@code type: OTHER} and a sound.
 *
 * <p>It is here because the <em>type</em> is not decoration. {@code token-link} is one of three
 * {@code OTHER} abilities, and {@code OTHER} is the branch in
 * {@link dev.matswuuu.simulator.beeswarm.ability.AbilityService#select} that makes an ability
 * eligible regardless of what the player is doing — a fifth ability here with no fields would
 * carry nothing, but one declared {@code POLLEN} would be eligible in a field and never
 * anywhere else, which is a different ability.
 *
 * <p>What reads it is {@code TriangulationData}: the monolith's
 * {@code GamePlayerCollectLinkTokenListener} paired two collected tokens and
 * {@code TriangulationManagerImpl} then paid {@code TriangulationAbility}'s pollen for every token
 * inside the triangle. That is three classes, two payloads ({@code bss:triangulate},
 * {@code bss:triangulate-c}) and a {@code TokensRemovePayload}, none of which exists here.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TokenLink extends AbstractAbility {
}
