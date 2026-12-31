package dev.matswuuu.simulator.beeswarm.bee.ability.tokenlink;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

/**
 * A token link spawns whatever its bee is doing. On collect, every other ability token of the owner
 * is collected at once, except other token links. It has no fields of its own.
 * <pre>
 * - type: token-link
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class TokenLinkAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING, AbilitySpawnType.IDLING);

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        return copyTo(new TokenLinkAbility(), properties);
    }

}
