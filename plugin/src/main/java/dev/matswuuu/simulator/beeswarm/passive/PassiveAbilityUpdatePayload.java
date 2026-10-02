package dev.matswuuu.simulator.beeswarm.passive;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * The body of {@code bss:psv-update}: which passives the client should stop drawing, and which it
 * should draw with what data. The monolith's
 * {@code dev.matswuuu.beeswarm.payload.passive.PassiveAbilityUpdatePayload}, both fields and the
 * one-argument convenience constructor.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#PASSIVE_ABILITY_UPDATE} is
 * {@code "bss:psv-update"}, declared in the frozen {@code commons} module before this slice existed,
 * and {@link PassiveAbilityService} sends on it verbatim. The monolith's constant was
 * {@code MessageChannel.PASSIVE_ABILITY_UPDATE} — the same string — so there was nothing to add and
 * nothing to rename. {@code commons/} is byte-for-byte unchanged by this slice.
 *
 * <h2>The client listener is not ported, and the shape is already the server's</h2>
 *
 * <p>{@code dev.matswuuu.beeswarm.hud.listener.passive.PassiveAbilityUpdatePayloadListener} lived in
 * {@code beeswarm-mod-ui} and drew a {@code PassiveAbilityElement} per entry into the HUD layout.
 * There is no mod code in this port and UI is out of scope, so there is nothing to port
 * <em>to</em> — and when a client arrives it will read this record, because a {@code record} with two
 * components is exactly what a Jackson payload class is. {@link
 * dev.matswuuu.simulator.beeswarm.token.TokensRemovePayload} is the sibling that made the same
 * argument for the same reason.
 *
 * <h2>Both collections are copied, and neither is aliased</h2>
 *
 * <p>The monolith's Lombok {@code @Value} held the caller's collections by reference, and its one
 * caller built them with {@code Map.of(passiveAbility, passiveData)} — an immutable map. Copying is
 * what lets {@link PassiveAbilityService} build the map incrementally without every caller
 * remembering that the payload keeps the reference, and {@link Set#of()} for
 * {@code removePassives} is the monolith's {@code Collections.emptySet()}.
 *
 * <p>A {@code LinkedHashSet}/{@code LinkedHashMap} rather than {@code HashSet}/{@code HashMap}: a
 * payload whose entry order changed between two sends would be a nuisance to diff in a packet
 * capture, and the passive order here is the enum's own.
 *
 * @see PassiveAbilityService
 */
public record PassiveAbilityUpdatePayload(Set<PassiveAbility> removePassives,
                                          Map<PassiveAbility, PassiveAbilityData> addPassives) {

    /**
     * The monolith's one-argument constructor: an addition-only update, which is what both of its
     * methods sent.
     */
    public PassiveAbilityUpdatePayload(Map<PassiveAbility, PassiveAbilityData> addPassives) {
        this(Set.of(), addPassives);
    }

    public PassiveAbilityUpdatePayload {
        removePassives = Collections.unmodifiableSet(new LinkedHashSet<>(
                removePassives == null ? Set.of() : removePassives));
        addPassives = Collections.unmodifiableMap(new LinkedHashMap<>(
                addPassives == null ? Map.of() : addPassives));
    }

}