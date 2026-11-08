package dev.matswuuu.simulator.beeswarm.requirement.config;

import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.config.Requirement;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Feed a number of treats to bees, optionally of one treat.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FeedBeeRequirement extends Requirement {

    /**
     * Keys this requirement uses in the {@link dev.matswuuu.simulator.requirement.listener.RequirementListener.Context}
     * of a completion event. They have to be unique per requirement type: every listener is invoked
     * for every event, so a shared key would let feeding a bee advance - or be advanced by - other
     * requirement types and unrelated core events such as a shop purchase, which also reports
     * {@code quantity}.
     */
    public static final String QUANTITY = "feedBeeQuantity";
    public static final String TREAT_NAME = "feedBeeTreatName";

    /**
     * The name of the treat that counts. Null means any treat.
     */
    private String treatName;
    @Valid
    private BigNumber quantity = new BigNumber(1);

    public boolean matches(String treatName) {
        return this.treatName == null || this.treatName.equals(treatName);
    }

}
