package dev.matswuuu.simulator.beeswarm.requirement.listener;

import dev.matswuuu.simulator.beeswarm.requirement.config.FeedBeeRequirement;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.requirement.config.Requirement;
import dev.matswuuu.simulator.requirement.listener.AbstractRequirementListener;

public class FeedBeeRequirementListener
        extends AbstractRequirementListener<RequirementContext> {

    public FeedBeeRequirementListener(RequirementService requirementService) {
        super(requirementService);
    }

    @Override
    protected boolean supports(Requirement requirement, Context context) {
        String treatName = context.getData(FeedBeeRequirement.TREAT_NAME);
        return requirement instanceof FeedBeeRequirement feedBeeRequirement
                && feedBeeRequirement.matches(treatName);
    }

    @Override
    protected BigNumber getCount(Context context) {
        return context.getData(FeedBeeRequirement.QUANTITY);
    }

}
