package dev.matswuuu.simulator.beeswarm.requirement.listener;

import dev.matswuuu.simulator.beeswarm.requirement.config.CollectBeeAbilityRequirement;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.Requirement;
import dev.matswuuu.simulator.requirement.listener.AbstractRequirementListener;

public class CollectBeeAbilityRequirementListener
        extends AbstractRequirementListener<RequirementContext> {

    public CollectBeeAbilityRequirementListener(RequirementService requirementService) {
        super(requirementService);
    }

    @Override
    protected boolean supports(Requirement requirement, Context context) {
        String abilityName = context.getData(CollectBeeAbilityRequirement.ABILITY_NAME);
        return requirement instanceof CollectBeeAbilityRequirement collectBeeAbilityRequirement
                && collectBeeAbilityRequirement.matches(abilityName);
    }

    @Override
    protected BigNumber getCount(Context context) {
        return context.getData(CollectBeeAbilityRequirement.QUANTITY);
    }

}
