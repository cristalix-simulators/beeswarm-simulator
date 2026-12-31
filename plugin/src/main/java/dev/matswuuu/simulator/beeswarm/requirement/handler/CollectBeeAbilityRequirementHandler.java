package dev.matswuuu.simulator.beeswarm.requirement.handler;

import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityService;
import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.beeswarm.requirement.config.CollectBeeAbilityRequirement;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementDescription;
import dev.matswuuu.simulator.requirement.handler.AbstractRequirementHandler;

public class CollectBeeAbilityRequirementHandler
        extends AbstractRequirementHandler<RequirementContext, CollectBeeAbilityRequirement> {

    private final BeeAbilityService beeAbilityService;

    public CollectBeeAbilityRequirementHandler(BeeAbilityService beeAbilityService) {
        this.beeAbilityService = beeAbilityService;
    }

    @Override
    public BigNumber getRequired(CollectBeeAbilityRequirement requirement) {
        return requirement.getQuantity();
    }

    @Override
    public RequirementDescription getDescription(RequirementContext context,
                                                 CollectBeeAbilityRequirement requirement) {
        String abilityName = requirement.getAbilityName();
        if (abilityName == null) {
            return RequirementDescription.builder()
                    .displayName(SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_COLLECT_BEE_ABILITY))
                    .build();
        }

        String abilityDisplayName = beeAbilityService.getDefinition(abilityName)
                .map(BeeAbilityDefinition::getDisplayName)
                .orElseThrow(() -> new IllegalStateException(
                        "No bee ability found for name: %s".formatted(abilityName)));
        return RequirementDescription.builder()
                .displayName(SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_COLLECT_BEE_ABILITY_SPECIFIC,
                        abilityDisplayName))
                .build();
    }

}
