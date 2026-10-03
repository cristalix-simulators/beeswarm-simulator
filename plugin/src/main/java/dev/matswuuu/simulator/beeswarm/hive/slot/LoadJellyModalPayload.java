package dev.matswuuu.simulator.beeswarm.hive.slot;

import java.util.Collections;
import java.util.Map;

/**
 * The body of {@code bss:jelly-modal-l}: what this jelly would do to this bee. The monolith's
 * {@code dev.matswuuu.beeswarm.payload.hive.jelly.LoadJellyModalPayload}.
 *
 * <p>The channel is {@link dev.matswuuu.simulator.beeswarm.BssChannel#HIVE_SLOT_JELLY_MODAL_LOAD},
 * frozen at {@code "bss:jelly-modal-l"}. {@code BssChannel} is byte-for-byte unchanged by this slice.
 *
 * <h2>Who reads this: not the client, and that is Wave 3</h2>
 *
 * <p>{@code mod} is a twelve-line entrypoint. Ported anyway for {@link HiveSlotMenuOpenPayload}'s
 * reason: the arithmetic behind these two maps is the jelly's own ladder and is pinned by
 * {@code BssJellyWiringTest}, and the send is a real call on the platform's
 * {@code MessageService}.
 *
 * <h2>{@code rarityProbabilities} is copied, because the ladder is a live map</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly#getChances()} is a mutable
 * {@link EnumMap} the jelly owns and {@code normalize} rewrites in place. The monolith iterated its
 * key set into a fresh {@link java.util.HashMap} before sending; this copies into an unmodifiable
 * {@link java.util.LinkedHashMap} instead, which is the same defence plus a stable key order — the
 * ladder's own order — so two sends of an unchanged jelly diff cleanly in a packet capture.
 */
public record LoadJellyModalPayload(int beeIndex,
                                    String itemName,
                                    long itemAmount,
                                    Map<dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity, Double> rarityProbabilities,
                                    double giftedProbability) {

    public LoadJellyModalPayload {
        rarityProbabilities = rarityProbabilities == null ? Map.of()
                : Collections.unmodifiableMap(
                        new java.util.LinkedHashMap<>(rarityProbabilities));
    }

}
