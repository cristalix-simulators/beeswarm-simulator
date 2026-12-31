package dev.matswuuu.simulator.beeswarm.requirement.config;

import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.config.Requirement;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Destroy a number of sprouts, optionally of one kind.
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.sprout.SproutService} credits every online player who
 * dealt damage to a sprout when it is destroyed, not only the rewarded top damage dealers.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DestroySproutRequirement extends Requirement {

    /**
     * Keys this requirement uses in the {@link dev.matswuuu.simulator.requirement.listener.RequirementListener.Context}
     * of a completion event. They have to be unique per requirement type, see {@link KillMobRequirement}.
     */
    public static final String QUANTITY = "destroySproutQuantity";
    public static final String SPROUT_NAME = "destroySproutName";

    /**
     * The name of the sprout definition that counts. Null means any sprout.
     */
    private String sproutName;
    @Valid
    private BigNumber quantity = new BigNumber(1);

    public boolean matches(String sproutName) {
        return this.sproutName == null || this.sproutName.equals(sproutName);
    }

}
