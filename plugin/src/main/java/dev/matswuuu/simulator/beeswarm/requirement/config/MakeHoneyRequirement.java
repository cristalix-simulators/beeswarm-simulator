package dev.matswuuu.simulator.beeswarm.requirement.config;

import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.config.Requirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Make an amount of honey: converted by the bees at the hive, or converted instantly for any reason,
 * such as the instant conversion stat, goo or an instant converter.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MakeHoneyRequirement extends Requirement {

    /**
     * Key this requirement uses in the {@link dev.matswuuu.simulator.requirement.listener.RequirementListener.Context}
     * of a completion event. It has to be unique per requirement type: every listener is invoked for
     * every event, so a shared key would let making honey advance - or be advanced by - other
     * requirement types and unrelated core events such as a shop purchase, which also reports
     * {@code quantity}.
     */
    public static final String QUANTITY = "makeHoneyQuantity";

    @Valid
    @NotNull
    private BigNumber quantity;

}
