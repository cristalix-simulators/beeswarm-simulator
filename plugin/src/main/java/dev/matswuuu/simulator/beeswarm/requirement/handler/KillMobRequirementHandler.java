package dev.matswuuu.simulator.beeswarm.requirement.handler;

import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.beeswarm.requirement.config.KillMobRequirement;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementDescription;
import dev.matswuuu.simulator.requirement.handler.AbstractRequirementHandler;

public class KillMobRequirementHandler
        extends AbstractRequirementHandler<RequirementContext, KillMobRequirement> {

    @Override
    public BigNumber getRequired(KillMobRequirement requirement) {
        return requirement.getQuantity();
    }

    /**
     * Names the mob by its config name: there is no mob config to read a display name from yet.
     */
    @Override
    public RequirementDescription getDescription(RequirementContext context,
                                                 KillMobRequirement requirement) {
        String mobName = requirement.getMobName();
        String displayName = mobName == null
                ? SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_KILL_MOB)
                : SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_KILL_MOB_SPECIFIC, mobName);
        return RequirementDescription.builder()
                .displayName(displayName)
                .build();
    }

}
