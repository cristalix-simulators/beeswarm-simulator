package dev.matswuuu.simulator.beeswarm.hive.slot;

/**
 * The body of {@code bss:feed-bee-modal-r}: "what would feeding this treat to this bee do?" The
 * monolith's {@code dev.matswuuu.beeswarm.hive.slot.payload.BeeFeedModalRequestLoadPayload} — two
 * fields, both verbatim, on the frozen channel
 * {@link dev.matswuuu.simulator.beeswarm.BssChannel#HIVE_SLOT_FEED_BEE_MODAL_REQUEST}.
 */
public record BeeFeedModalRequestLoadPayload(int beeIndex, String itemName) {
}
