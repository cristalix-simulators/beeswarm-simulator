package dev.matswuuu.simulator.beeswarm.requirement.listener;

import dev.matswuuu.simulator.beeswarm.requirement.config.KillMobRequirement;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.Requirement;
import dev.matswuuu.simulator.requirement.listener.AbstractRequirementListener;

public class KillMobRequirementListener
        extends AbstractRequirementListener<RequirementContext> {

    public KillMobRequirementListener(RequirementService requirementService) {
        super(requirementService);
    }

    @Override
    protected boolean supports(Requirement requirement, Context context) {
        String mobName = context.getData(KillMobRequirement.MOB_NAME);
        return requirement instanceof KillMobRequirement killMobRequirement
                && killMobRequirement.matches(mobName);
    }

    @Override
    protected BigNumber getCount(Context context) {
        return context.getData(KillMobRequirement.QUANTITY);
    }

}
