package dev.matswuuu.simulator.beeswarm.requirement.config;

import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.config.Requirement;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Kill a number of mobs, optionally of one kind.
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.mob.MobService} reports every kill with
 * {@link #QUANTITY} and {@link #MOB_NAME}, which is the id of the mob in the mob config.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class KillMobRequirement extends Requirement {

    /**
     * Keys this requirement uses in the {@link dev.matswuuu.simulator.requirement.listener.RequirementListener.Context}
     * of a completion event. They have to be unique per requirement type: every listener is invoked
     * for every event, so a shared key would let killing a mob advance - or be advanced by - other
     * requirement types and unrelated core events such as a shop purchase, which also reports
     * {@code quantity}.
     */
    public static final String QUANTITY = "killMobQuantity";
    public static final String MOB_NAME = "killMobName";

    /**
     * The id of the mob that counts. Null means any mob.
     */
    private String mobName;
    @Valid
    private BigNumber quantity = new BigNumber(1);

    public boolean matches(String mobName) {
        return this.mobName == null || this.mobName.equals(mobName);
    }

}
