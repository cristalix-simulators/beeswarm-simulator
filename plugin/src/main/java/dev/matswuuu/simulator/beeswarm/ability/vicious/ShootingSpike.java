package dev.matswuuu.simulator.beeswarm.ability.vicious;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Random;

/**
 * {@code shooting-spike}: fire {@link #getSpikes(int)} spikes outwards from where the token
 * landed, each dealing a random amount in {@code [minDamage, maxDamage)} and slowing whatever it
 * hits. Ported from the monolith's {@code hive.bee.ability.vicious.ShootingSpike}.
 *
 * <p>It is {@link Impale}'s sibling because both live in the monolith's {@code vicious.yml} and
 * share {@code type: ATTACK}, a sound key and {@code minDamage}/{@code maxDamage} — but the two
 * readers are genuinely different, and that is worth stating because the shared field names invite
 * the wrong assumption:
 *
 * <ul>
 *   <li>{@link Impale} deals {@code targetHealth × damagePercent}, clamped. Deterministic: the same
 *       mob at the same bee level always takes the same amount.</li>
 *   <li>A spike deals {@code nextInt(minDamage, maxDamage)} — <b>not</b> a fraction of anything.
 *       {@link #damage(Random)} is that draw, and {@link ShootingSpike} has no
 *       {@code damagePercent} field because the monolith's class had none.</li>
 * </ul>
 *
 * <p>So {@code minDamage} {@code 25} and {@code maxDamage} {@code 130} mean something different on
 * each, and {@code maxDamage} is <b>exclusive</b> for a spike: {@code RandomUtils.nextInt(min, max)}
 * from commons-lang3 is {@code min + random.nextInt(max - min)}, so a spike can deal
 * {@code 25..129} and never {@code 130}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShootingSpike extends AbstractAbility {

    /** Spikes fired, per bee level. {@code 1}. */
    private int spikes;

    /** Blocks the spikes reach. {@code 10}. */
    private int radius;

    /** Ticks of slowness per hit, in twentieths of a second. {@code 5} — see {@link #slowTicks()}. */
    private int slowDuration;

    /** Inclusive lower bound on one spike. {@code 25}. */
    private int minDamage;

    /** Exclusive upper bound on one spike. {@code 130}. */
    private int maxDamage;

    /** {@code spikes * beeLevel}, verbatim. */
    public int getSpikes(int beeLevel) {
        return spikes * beeLevel;
    }

    /**
     * One spike's damage: {@code minDamage + random.nextInt(maxDamage - minDamage)}, which is what
     * the monolith's {@code RandomUtils.nextInt(min, max)} is.
     *
     * <p>The {@link Random} is a parameter for {@link
       dev.matswuuu.simulator.beeswarm.utils.CalculationUtil#crit}'s
     * reason: the roll has to be reproducible under test, and a shared {@code Random} in a static
     * would make the test flaky rather than wrong.
     *
     * @throws IllegalArgumentException if {@code maxDamage <= minDamage}. The monolith's draw had
     *                                  the same precondition and the same failure, but from
     *                                  {@code nextInt} rather than from a named check — so a
     *                                  balance pass that set the two equal would have got an
     *                                  {@code IllegalArgumentException} out of a tick instead of a
     *                                  message naming the ability.
     */
    public int damage(Random random) {
        if (maxDamage <= minDamage) {
            throw new IllegalArgumentException("shooting-spike declares maxDamage " + maxDamage
                    + " and minDamage " + minDamage + "; the draw needs a non-empty range");
        }
        return minDamage + random.nextInt(maxDamage - minDamage);
    }

    /**
     * The slowness in Bukkit ticks, which is {@code slowDuration * 20}.
     *
     * <p>The monolith's listener wrote {@code new MobEffect(MobEffects.SLOWER_MOVEMENT,
     * token.getSlowDuration() * 20, 1, false, true)} — the config's {@code 5} is <b>seconds</b> and
     * the NMS constructor takes ticks. {@code slowDuration} stays the config's number rather than
     * becoming the tick count, so the field and the YAML still say the same thing.
     */
    public int slowTicks() {
        return slowDuration * 20;
    }
}
