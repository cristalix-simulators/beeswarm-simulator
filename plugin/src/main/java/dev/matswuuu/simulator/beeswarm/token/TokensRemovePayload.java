package dev.matswuuu.simulator.beeswarm.token;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * The body of {@code bss:tokens-remove}: the ids of tokens the client should stop drawing.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#TOKENS_REMOVE} is
 * {@code "bss:tokens-remove"}, declared in the frozen {@code commons} module before this slice
 * existed, and {@link TokenService#removeClientTokens} sends on it verbatim. The monolith's constant
 * was {@code MessageChannel.TOKENS_REMOVE = "bss:tokens-remove"} — the same string — so there was
 * nothing to add and nothing to rename. {@code BssChannel} is byte-for-byte unchanged by this slice;
 * {@code BssTokenWiringTest.theFrozenChannelListIsUnchangedAndStillCarriesTheTokenChannel} is the
 * pin.
 *
 * <h2>Why the server sends this at all, when the client already noticed the collection</h2>
 *
 * <p>The monolith sent it from exactly one caller — {@code TriangulationManagerImpl}, the
 * triangulation path — and <b>not</b> from {@code TokenService.tick} or {@code TokenService.collect}.
 * A proximity collection needs no message: the client's own {@code TokenService} ran the same
 * intersection every tick ({@code Token.intersects(EntityPlayer)}) and played {@code collect} by
 * itself. A triangulation collection does, because the tokens were inside a triangle rather than
 * under a player, so the client had no reason to have removed them.
 *
 * <p>That asymmetry is preserved: {@code TokenService.tick} and {@code TokenService.collect} do not
 * send this, and {@link TokenService#removeClientTokens} is a separate call the triangulation slice
 * makes alongside its {@code collect}.
 *
 * <h2>The client listener is not ported, and the shape is already the server's</h2>
 *
 * <p>{@code dev.matswuuu.beeswarm.token.listener.TokensRemovePayloadListener} lived in
 * {@code beeswarm-mod-mob} and was four lines: look each id up, {@code token.onCollect(null)},
 * {@code removeToken(id)}. There is no {@code mod} code in this port, so there is nothing to port
 * <em>to</em> — and when a client arrives it will read this record, because a {@code record} with one
 * component is exactly what a Jackson payload class is. {@code BssChannel} already declares the
 * channel the platform's {@code MessageService} will carry it on.
 */
public record TokensRemovePayload(Set<UUID> tokenIds) {

    public TokensRemovePayload {
        // Copied into a LinkedHashSet rather than aliased: the monolith's Lombok @Value held the
        // caller's Set by reference, and TokenService.removeClientTokens builds its ids with
        // Collectors.toSet() - a HashSet whose iteration order is unspecified, and a payload whose
        // field order changed between two sends would be a nuisance to diff in a packet capture.
        tokenIds = Collections.unmodifiableSet(new LinkedHashSet<>(
                tokenIds == null ? Set.of() : tokenIds));
    }

}