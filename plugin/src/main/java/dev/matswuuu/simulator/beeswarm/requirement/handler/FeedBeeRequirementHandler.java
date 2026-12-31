package dev.matswuuu.simulator.beeswarm.requirement.handler;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.beeswarm.requirement.config.FeedBeeRequirement;
import dev.matswuuu.simulator.beeswarm.treat.config.TreatConfig;
import dev.matswuuu.simulator.beeswarm.treat.config.TreatDefinition;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementDescription;
import dev.matswuuu.simulator.requirement.handler.AbstractRequirementHandler;

public class FeedBeeRequirementHandler
        extends AbstractRequirementHandler<RequirementContext, FeedBeeRequirement> {

    private final ConfigSupplier<TreatConfig> treatConfig;

    public FeedBeeRequirementHandler(ConfigSupplier<TreatConfig> treatConfig) {
        this.treatConfig = treatConfig;
    }

    @Override
    public BigNumber getRequired(FeedBeeRequirement requirement) {
        return requirement.getQuantity();
    }

    @Override
    public RequirementDescription getDescription(RequirementContext context,
                                                 FeedBeeRequirement requirement) {
        String treatName = requirement.getTreatName();
        if (treatName == null) {
            return RequirementDescription.builder()
                    .displayName(SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_FEED_BEE))
                    .build();
        }

        String treatDisplayName = treatConfig.get().getTreats().stream()
                .filter(definition -> definition.getName().equals(treatName))
                .findFirst()
                .map(TreatDefinition::getDisplayName)
                .orElseThrow(() -> new IllegalStateException(
                        "No treat found for name: %s".formatted(treatName)));
        return RequirementDescription.builder()
                .displayName(SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_FEED_BEE_TREAT, treatDisplayName))
                .build();
    }

}
