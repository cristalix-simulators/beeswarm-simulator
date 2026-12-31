package dev.matswuuu.simulator.beeswarm.requirement.listener;

import dev.matswuuu.simulator.beeswarm.requirement.config.MakeHoneyRequirement;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.Requirement;
import dev.matswuuu.simulator.requirement.listener.AbstractRequirementListener;

public class MakeHoneyRequirementListener
        extends AbstractRequirementListener<RequirementContext> {

    public MakeHoneyRequirementListener(RequirementService requirementService) {
        super(requirementService);
    }

    @Override
    protected boolean supports(Requirement requirement, Context context) {
        return requirement instanceof MakeHoneyRequirement;
    }

    @Override
    protected BigNumber getCount(Context context) {
        return context.getData(MakeHoneyRequirement.QUANTITY);
    }

}
