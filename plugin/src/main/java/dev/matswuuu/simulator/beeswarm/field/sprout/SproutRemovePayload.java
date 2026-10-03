package dev.matswuuu.simulator.beeswarm.field.sprout;

/**
 * The body of {@code bss:sprout-remove}: which field's sprout just went away.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#SPROUT_REMOVE} is
 * {@code "bss:sprout-remove"}, declared in the frozen {@code commons} module before this slice
 * existed, and {@link SproutService#removeSprout} sends on it verbatim. The monolith's constant was
 * {@code MessageChannel.SPROUT_REMOVE}, the same string.
 *
 * <p>The monolith broadcast it with {@code ModTransferManager.get().sendAll(...)} rather than
 * per-player, and that is preserved: {@link SproutService#removeSprout} sends it to every online
 * player at once through {@link MessageService#send(Iterable, String, Object, Class)}, because a
 * sprout is a world object rather than anything one player owns.
 *
 * <p><b>No other argument, and the two the monolith did not send are worth naming.</b> It did not
 * say whether the sprout popped or timed out, so a client cannot tell a reward from an expiry from
 * this packet — it has to have been watching {@link #required} to know. And it does not carry the
 * reward table: the reward arrives on {@code bss:reward-screen} from the platform's
 * {@code RewardService}, to the players it pays, separately from this broadcast.
 *
 * @param field the field's name
 */
public record SproutRemovePayload(String field) {
}
