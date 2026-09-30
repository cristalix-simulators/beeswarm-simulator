package dev.matswuuu.simulator.beeswarm.ability.mark;

import dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code pollen-mark}: leave a mark on the field that buffs {@code POLLEN} to everybody standing
 * in it, for {@link #getPerLevelDuration()} milliseconds per bee level. Ported from the monolith's
 * {@code hive.bee.ability.mark.Mark}.
 *
 * <h2>The only ability that was a {@code Mark} and not a {@code TokenLink}</h2>
 *
 * <p>The monolith's two "put something on the map and let it act" abilities are {@code Mark} and
 * {@link dev.matswuuu.simulator.beeswarm.ability.tokenlink.TokenLink}, and the difference is the
 * lifetime. A {@code TokenLink} exists only to be consumed by a triangle; a {@code Mark} is placed
 * and left, with {@code duration: 7} seconds and
 * {@code perLevelDuration: 200} milliseconds added per bee level. So a level-20 bee's mark lives
 * {@code 7000 + 4000} ms.
 *
 * <h2>None of the mark behaviour is portable, and all three of its payload channels are absent</h2>
 *
 * <p>A mark is a hologram plus a zone, and the monolith's side was
 * {@code dev.matswuuu.beeswarm.bee.ability.listener.mark.AbilityMarkManager}:
 *
 * <ul>
 *   <li>{@code MarkData} holds one {@code AxisAlignedBB} per marked block — the NMS bounding box
 *       this platform has no equivalent of (see {@link
   dev.matswuuu.simulator.beeswarm.ability.AbstractAbility}).</li>
 *   <li>{@code MarkAddPayload} rides {@code bss:mark-add}, which <b>is</b> on {@code BssChannel}
 *       already and stays frozen — so the channel is not the blocker, the {@code MarkData} and the
 *       {@code Display} behind it are.</li>
 *   <li>{@code GamePlayerQuitMarkEventListener} removed a player's marks on quit, which needs a
 *       quit hook this repository does not have for a mark it cannot place.</li>
 * </ul>
 *
 * <p>What is ported is the three numbers plus one buff, and the buff is the interesting one:
 * {@code POLLEN} at {@code +0.5} is declared {@code flat} here and {@code percentage} in the
 * monolith, so it would otherwise have bound and granted nothing.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Mark extends AbstractBoostAbility {

    /** The client model key, {@code pollen-mark-model}. Opaque here; see {@link BearMorphAbility}. */
    private String modelPath;

    /** Blocks across the mark. {@code 7}. */
    private double size;

    /**
     * Milliseconds added to the mark's life per bee level. {@code 200}.
     *
     * <p>Milliseconds, not seconds, and not the same unit as {@link #getDuration()} — which is
     * {@code 7}. So a level-20 mark lives {@code (7 * 1000) + 20 * 200} ms. The two units coexist
     * in one class in the monolith too; they are kept apart rather than normalised.
     */
    private long perLevelDuration;

    /** The mark's whole life at bee level zero, in milliseconds. */
    public long lifetimeMillis(int beeLevel) {
        return (long) (getDuration() * 1000) + perLevelDuration * beeLevel;
    }
}
