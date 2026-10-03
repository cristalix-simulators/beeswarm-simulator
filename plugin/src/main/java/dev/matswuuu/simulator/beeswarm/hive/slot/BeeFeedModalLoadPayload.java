package dev.matswuuu.simulator.beeswarm.hive.slot;

/**
 * The body of {@code bss:feed-bee-modal-l}: what feeding this treat to this bee would do. The
 * monolith's {@code dev.matswuuu.beeswarm.hive.slot.payload.BeeFeedModalLoadPayload}.
 *
 * <h2>Who reads this: not the client, and that is Wave 3</h2>
 *
 * <p>{@code mod} is a twelve-line entrypoint. Ported anyway for {@link HiveSlotMenuOpenPayload}'s
 * reason. {@code treatBond} is real arithmetic — it is
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreatFeedService#bondPerTreat}, the monolith's
 * own curve — and {@code giftedRequired} is the one field with no source; see
 * {@link BeeFeedModalRequestListener}'s comment on it.
 */
public record BeeFeedModalLoadPayload(int beeIndex,
                                      HiveSlotBeeData beeData,
                                      boolean vip,
                                      String itemName,
                                      long totalItem,
                                      long treatBond,
                                      long giftedRequired) {
}
