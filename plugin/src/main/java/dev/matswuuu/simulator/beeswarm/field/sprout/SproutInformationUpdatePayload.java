package dev.matswuuu.simulator.beeswarm.field.sprout;

/**
 * The body of {@code bss:sprout-info-upd}: how one player's contribution to one sprout compares to
 * everyone else's, once a second.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#SPROUT_INFORMATION_UPDATE} is
 * {@code "bss:sprout-info-upd"}, declared in the frozen {@code commons} module before this slice
 * existed, and {@link SproutService#sendInformationUpdate} sends on it verbatim. The monolith's
 * constant was {@code MessageChannel.SPROUT_INFORMATION_UPDATE}, the same string.
 *
 * <h2>It is the monolith's four arguments, all of them</h2>
 *
 * <pre>{@code
 *     ModTransferManager.get().send(MessageChannel.SPROUT_INFORMATION_UPDATE, player,
 *             field.getName(),
 *             collected.getOrDefault(playerId, 0L).intValue(),
 *             (int) total,
 *             rewardedPlayers.containsKey(playerId));
 * }</pre>
 *
 * <p>Nothing is dropped and nothing is added. The {@code rewarded} boolean is the useful one: it is
 * {@link SproutService#getRewardedPlayers} membership recomputed every sweep, so a client can show
 * a player whether they are currently inside the top 40% — before the sprout pops, not after.
 *
 * <h2>{@code collected} is a {@code long} and the monolith narrowed it to an {@code int}</h2>
 *
 * <p>Kept as a {@code long} rather than reproducing the {@code int} cast, and this is the one place
 * in the payload family where the narrowing is <b>not</b> carried. The reason is the number a
 * sprout's health is: the shipped {@code commonsprout} is 1 000 000–10 000 000 pollen before the
 * field scaling, and a player's share of that overflows an {@code int} at about 2.1 million.
 * Narrowing it would make a mid-game player's own contribution read as a negative or wrapped number
 * on their screen.
 *
 * <p>The {@code int} cast on {@code total} <em>is</em> kept, in
 * {@link SproutService#sendInformationUpdate}, because it is the same cast the monolith made and
 * this payload's {@code total} is a progress fraction rather than a per-player figure. The
 * asymmetry is stated rather than made silently; {@code SproutService} is where it lives.
 *
 * <h2>The client listener is not ported</h2>
 *
 * <p>{@code beeswarm-mod-mob}'s {@code SproutInformationUpdateMessageListener}. The same position
 * {@link dev.matswuuu.simulator.beeswarm.token.TokensRemovePayload} is in: no {@code mod} code in
 * this port, and a {@code record} is what a Jackson payload class is.
 *
 * @param field    the field's name
 * @param collected this player's own contribution so far, zero if they have not collected here
 * @param total    everyone's contribution so far
 * @param rewarded whether a pop right now would pay this player
 */
public record SproutInformationUpdatePayload(String field, long collected, long total, boolean rewarded) {
}
