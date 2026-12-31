package dev.matswuuu.simulator.beeswarm.requirement.listener;

import dev.matswuuu.simulator.beeswarm.requirement.config.DestroySproutRequirement;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.Requirement;
import dev.matswuuu.simulator.requirement.listener.AbstractRequirementListener;

public class DestroySproutRequirementListener
        extends AbstractRequirementListener<RequirementContext> {

    public DestroySproutRequirementListener(RequirementService requirementService) {
        super(requirementService);
    }

    @Override
    protected boolean supports(Requirement requirement, Context context) {
        String sproutName = context.getData(DestroySproutRequirement.SPROUT_NAME);
        return requirement instanceof DestroySproutRequirement destroySproutRequirement
                && destroySproutRequirement.matches(sproutName);
    }

    @Override
    protected BigNumber getCount(Context context) {
        return context.getData(DestroySproutRequirement.QUANTITY);
    }

}
