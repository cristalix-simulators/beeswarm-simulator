package dev.matswuuu.simulator.beeswarm.requirement.handler;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.beeswarm.requirement.config.DestroySproutRequirement;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutDefinition;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementDescription;
import dev.matswuuu.simulator.requirement.handler.AbstractRequirementHandler;

public class DestroySproutRequirementHandler
        extends AbstractRequirementHandler<RequirementContext, DestroySproutRequirement> {

    private final ConfigSupplier<SproutConfig> sproutConfig;

    public DestroySproutRequirementHandler(ConfigSupplier<SproutConfig> sproutConfig) {
        this.sproutConfig = sproutConfig;
    }

    @Override
    public BigNumber getRequired(DestroySproutRequirement requirement) {
        return requirement.getQuantity();
    }

    @Override
    public RequirementDescription getDescription(RequirementContext context,
                                                 DestroySproutRequirement requirement) {
        String sproutName = requirement.getSproutName();
        if (sproutName == null) {
            return RequirementDescription.builder()
                    .displayName(SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_DESTROY_SPROUT))
                    .build();
        }

        SproutDefinition definition = sproutConfig.get().getSprouts().stream()
                .filter(sprout -> sprout.getName().equals(sproutName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No sprout found for name: %s".formatted(sproutName)));
        return RequirementDescription.builder()
                .displayName(SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_DESTROY_SPROUT_SPECIFIC,
                        definition.getRarity().getTextColor(), definition.getDisplayName()))
                .build();
    }

}
