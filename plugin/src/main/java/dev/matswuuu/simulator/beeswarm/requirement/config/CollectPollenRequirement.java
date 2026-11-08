package dev.matswuuu.simulator.beeswarm.requirement.config;

import dev.matswuuu.simulator.beeswarm.flower.FlowerColor;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.config.Requirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Collect an amount of pollen from flowers, optionally of one color and on one field. Pollen
 * instantly converted into honey while collecting counts as collected; pollen discarded because the
 * bag is full does not.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CollectPollenRequirement extends Requirement {

    /**
     * Keys this requirement uses in the {@link dev.matswuuu.simulator.requirement.listener.RequirementListener.Context}
     * of a completion event. They have to be unique per requirement type: every listener is invoked
     * for every event, so a shared key would let collecting pollen advance - or be advanced by - other
     * requirement types and unrelated core events such as a shop purchase, which also reports
     * {@code quantity}.
     */
    public static final String QUANTITY = "collectPollenQuantity";
    public static final String COLOR = "collectPollenColor";
    public static final String FIELD_NAME = "collectPollenFieldName";

    /**
     * The color of the flowers that count. Null means any color.
     */
    private FlowerColor color;
    /**
     * The name of the field whose flowers count. Null means any field.
     */
    private String fieldName;
    @Valid
    @NotNull
    private BigNumber quantity;

    public boolean matches(FlowerColor color, String fieldName) {
        return (this.color == null || this.color == color)
                && (this.fieldName == null || this.fieldName.equals(fieldName));
    }

}
