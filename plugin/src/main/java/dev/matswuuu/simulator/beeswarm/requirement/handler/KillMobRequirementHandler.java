package dev.matswuuu.simulator.beeswarm.requirement.handler;

import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.beeswarm.mob.MobService;
import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.beeswarm.requirement.config.KillMobRequirement;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementDescription;
import dev.matswuuu.simulator.requirement.handler.AbstractRequirementHandler;

public class KillMobRequirementHandler
        extends AbstractRequirementHandler<RequirementContext, KillMobRequirement> {

    private final MobService mobService;

    public KillMobRequirementHandler(MobService mobService) {
        this.mobService = mobService;
    }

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

        String displayName;
        if (mobName == null) {
            displayName = BeeSwarmI18n.REQUIREMENT_KILL_MOB;
        } else {
            MobDefinition mobDefinition = mobService.requireMobDefinition(mobName);
            displayName = SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_KILL_MOB_SPECIFIC, mobDefinition.getDisplayName());
        }

        return RequirementDescription.builder()
                .displayName(displayName)
                .build();
    }

}
