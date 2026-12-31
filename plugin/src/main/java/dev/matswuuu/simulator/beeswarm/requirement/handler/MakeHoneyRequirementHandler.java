package dev.matswuuu.simulator.beeswarm.requirement.handler;

import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.beeswarm.requirement.config.MakeHoneyRequirement;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementDescription;
import dev.matswuuu.simulator.requirement.handler.AbstractRequirementHandler;

public class MakeHoneyRequirementHandler
        extends AbstractRequirementHandler<RequirementContext, MakeHoneyRequirement> {

    @Override
    public BigNumber getRequired(MakeHoneyRequirement requirement) {
        return requirement.getQuantity();
    }

    @Override
    public RequirementDescription getDescription(RequirementContext context,
                                                 MakeHoneyRequirement requirement) {
        return RequirementDescription.builder()
                .displayName(SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_MAKE_HONEY))
                .build();
    }

}
