package dev.matswuuu.simulator.beeswarm.requirement.config;

import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.config.Requirement;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Collect a number of bee ability tokens, optionally of one ability.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CollectBeeAbilityRequirement extends Requirement {

    /**
     * Keys this requirement uses in the {@link dev.matswuuu.simulator.requirement.listener.RequirementListener.Context}
     * of a completion event. They have to be unique per requirement type: every listener is invoked
     * for every event, so a shared key would let collecting a token advance - or be advanced by -
     * other requirement types and unrelated core events such as a shop purchase, which also reports
     * {@code quantity}.
     */
    public static final String QUANTITY = "collectBeeAbilityQuantity";
    public static final String ABILITY_NAME = "collectBeeAbilityName";

    /**
     * The name of the ability whose tokens count. Null means any ability.
     */
    private String abilityName;
    @Valid
    private BigNumber quantity = new BigNumber(1);

    public boolean matches(String abilityName) {
        return this.abilityName == null || this.abilityName.equals(abilityName);
    }

}
