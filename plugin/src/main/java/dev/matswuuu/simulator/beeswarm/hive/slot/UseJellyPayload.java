package dev.matswuuu.simulator.beeswarm.hive.slot;

/**
 * The body of {@code bss:use-jelly}: reroll the bee in this hive slot with this jelly. The monolith's
 * {@code dev.matswuuu.beeswarm.payload.hive.jelly.UseJellyPayload}.
 *
 * <p>{@code amount} is an {@code int} here and a {@code long} in {@link HiveSlotItemUsePayload},
 * because the monolith's jelly {@code amount} was an {@code int} and
 * {@code JellyManager.transformBee} returned an {@code int} of jellies charged. The asymmetry is
 * preserved rather than tidied; both are bounded by what the player holds.
 */
public record UseJellyPayload(int beeIndex, String itemName, int amount,
                              JellyUsageSettings settings) {
}
