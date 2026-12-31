package dev.matswuuu.simulator.beeswarm.bee.ability.tokenlink;

import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Collects every other ability token of its owner at once when they collect its token, except other
 * token links.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TokenLinkAbility extends BeeAbility {

    public static final String TYPE = "token-link";

}
