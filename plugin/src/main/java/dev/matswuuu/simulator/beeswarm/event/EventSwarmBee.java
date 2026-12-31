package dev.matswuuu.simulator.beeswarm.event;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;

import java.time.Duration;

/**
 * A bee of a player's swarm as it was when the player registered for an event, taken along to the
 * event server in the player's event metadata. It holds just what the event needs to draw the bee and
 * have it fight.
 */
@Data
public class EventSwarmBee {

    /**
     * The hive slot the bee lives in, which identifies it in the swarm.
     */
    private int slotId;
    private int level;
    /**
     * Damage of one strike, {@code 0} for a bee that does not attack.
     */
    private double damage;
    /**
     * Also the bee's attack cooldown, {@code null} for a bee that does not attack.
     */
    private Duration attackAnimationDuration;
    /**
     * {@code null} if the bee has no model and is not drawn.
     */
    private ModelDisplay modelDisplay;
    private String attackAnimation;

    public static EventSwarmBee from(int slotId, Bee bee) {
        BigNumber damage = bee.getDamage();
        ModelDisplay model = bee.getModelDisplay();

        EventSwarmBee eventBee = new EventSwarmBee();
        eventBee.setSlotId(slotId);
        eventBee.setLevel(bee.getLevel());
        eventBee.setDamage(damage == null ? 0 : damage.toDouble());
        eventBee.setAttackAnimationDuration(bee.getAttackAnimationDuration());
        eventBee.setModelDisplay(model != null && model.isValid() ? model : null);
        eventBee.setAttackAnimation(bee.getAttackAnimation());
        return eventBee;
    }

    /**
     * @return whether the bee attacks at all: a bee without damage or an attack cooldown does not
     */
    public boolean canAttack() {
        return damage > 0 && attackAnimationDuration != null;
    }

}
