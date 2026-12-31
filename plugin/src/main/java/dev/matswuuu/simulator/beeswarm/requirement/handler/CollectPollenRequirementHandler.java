package dev.matswuuu.simulator.beeswarm.requirement.handler;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.FlowerColor;
import dev.matswuuu.simulator.beeswarm.i18n.BeeSwarmI18n;
import dev.matswuuu.simulator.beeswarm.requirement.config.CollectPollenRequirement;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementContext;
import dev.matswuuu.simulator.requirement.RequirementDescription;
import dev.matswuuu.simulator.requirement.handler.AbstractRequirementHandler;

public class CollectPollenRequirementHandler
        extends AbstractRequirementHandler<RequirementContext, CollectPollenRequirement> {

    private final FieldService fieldService;

    public CollectPollenRequirementHandler(FieldService fieldService) {
        this.fieldService = fieldService;
    }

    @Override
    public BigNumber getRequired(CollectPollenRequirement requirement) {
        return requirement.getQuantity();
    }

    @Override
    public RequirementDescription getDescription(RequirementContext context,
                                                 CollectPollenRequirement requirement) {
        FlowerColor color = requirement.getColor();
        String fieldName = requirement.getFieldName();

        String displayName;
        if (color == null && fieldName == null) {
            displayName = SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_COLLECT_POLLEN);
        } else if (fieldName == null) {
            displayName = SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_COLLECT_POLLEN_COLOR, colorName(color));
        } else if (color == null) {
            displayName = SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_COLLECT_POLLEN_FIELD,
                    fieldDisplayName(fieldName));
        } else {
            displayName = SimulatorI18n.of(BeeSwarmI18n.REQUIREMENT_COLLECT_POLLEN_COLOR_FIELD,
                    colorName(color), fieldDisplayName(fieldName));
        }

        return RequirementDescription.builder()
                .displayName(displayName)
                .build();
    }

    private String fieldDisplayName(String fieldName) {
        return fieldService.getField(fieldName)
                .map(Field::getDisplayName)
                .orElseThrow(() -> new IllegalStateException(
                        "No field found for name: %s".formatted(fieldName)));
    }

    private static String colorName(FlowerColor color) {
        return SimulatorI18n.of(switch (color) {
            case RED -> BeeSwarmI18n.REQUIREMENT_POLLEN_COLOR_RED;
            case BLUE -> BeeSwarmI18n.REQUIREMENT_POLLEN_COLOR_BLUE;
            case WHITE -> BeeSwarmI18n.REQUIREMENT_POLLEN_COLOR_WHITE;
        });
    }

}
