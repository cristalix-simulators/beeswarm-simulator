package dev.matswuuu.simulator.beeswarm.hive.slot;

/**
 * The body of {@code bss:jelly-modal-r}: "what would this jelly do to this bee?" The monolith's
 * {@code dev.matswuuu.beeswarm.payload.hive.jelly.RequestLoadJellyModalPayload} — two fields, both
 * verbatim.
 */
public record RequestLoadJellyModalPayload(int beeIndex, String itemName) {
}
