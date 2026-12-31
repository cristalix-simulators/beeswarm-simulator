package dev.matswuuu.simulator.beeswarm.requirement.listener;

import dev.matswuuu.simulator.beeswarm.flower.FlowerColor;
import dev.matswuuu.simulator.beeswarm.requirement.config.CollectPollenRequirement;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.Requirement;
import dev.matswuuu.simulator.requirement.listener.AbstractRequirementListener;

public class CollectPollenRequirementListener
        extends AbstractRequirementListener<RequirementContext> {

    public CollectPollenRequirementListener(RequirementService requirementService) {
        super(requirementService);
    }

    @Override
    protected boolean supports(Requirement requirement, Context context) {
        FlowerColor color = context.getData(CollectPollenRequirement.COLOR);
        String fieldName = context.getData(CollectPollenRequirement.FIELD_NAME);
        return requirement instanceof CollectPollenRequirement collectPollenRequirement
                && collectPollenRequirement.matches(color, fieldName);
    }

    @Override
    protected BigNumber getCount(Context context) {
        return context.getData(CollectPollenRequirement.QUANTITY);
    }

}
