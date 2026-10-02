package dev.matswuuu.simulator.beeswarm.bubble;

import dev.matswuuu.simulator.beeswarm.field.FieldPosition;

import java.util.UUID;

/**
 * One bubble. The monolith's {@code dev.matswuuu.beeswarm.bubble.Bubble} — and it is a strictly
 * smaller record, which is the whole difference between the two subsystems.
 *
 * <h2>No {@code flowerBlocks}, and that is not an omission</h2>
 *
 * <p>A flame captured the flowers its disc covered at spawn time and paid from them on every one of
 * its four sweeps. A bubble resolves the disc <b>once</b>, at the moment it pops, and then leaves
 * the world — so there is nothing to hold between spawn and pop. The record is three fields plus an
 * id because that is everything the two halves need:
 *
 * <ul>
 *   <li>{@link #playerId} — whose it is, and therefore who pays and who pops it;</li>
 *   <li>{@link #position()} — the block it sits on, which is both the disc's centre and the point
 *       the owner's distance is measured to;</li>
 *   <li>{@link #multiplier()} — what one pop is scaled by;</li>
 *   <li>{@link #removeTime()} — when it is swept away whether or not anyone was near it.</li>
 * </ul>
 *
 * <h2>{@link FieldPosition}, and the same narrowing the flame made</h2>
 *
 * <p>The monolith's {@code Location} is replaced by the repo's block position for the reason
 * {@link Flame} gives: it is what
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldService#getFlowerBlock(FieldPosition)} takes,
 * so nothing in the pop path needs a Bukkit type, and it cannot be mutated under a running sweep.
 *
 * <h2>What the payload carried and this does not</h2>
 *
 * <p>{@code SpawnBubblesPayload.BubbleData} held exactly {@code (x, y, z, removeTime)} — the
 * {@link #position()} and the {@link #removeTime()} — and its only reader is a client listener on
 * {@code bss:bubble-spawn}. Everything a client would draw from is here. See {@link BubbleService}
 * for why nothing is sent.
 */
public record Bubble(UUID playerId,
                     FieldPosition position,
                     double multiplier,
                     long removeTime) {

}
