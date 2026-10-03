package dev.matswuuu.simulator.beeswarm.challenge.ant;

/**
 * The body of {@code bss:ant-chl-start}: the countdown the client puts on screen.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#ANT_CHALLENGE_START} is
 * {@code "bss:ant-chl-start"}, declared in the frozen {@code commons} module before this slice
 * existed. The monolith's constant was {@code MessageChannel.ANT_CHALLENGE_START}, the same string,
 * and {@code BssChannel} is byte-for-byte unchanged by this slice.
 *
 * <h2>One number, and it is the millisecond duration</h2>
 *
 * <p>The monolith's mod handler registered this channel against {@code long.class} and passed the
 * value to {@code AntChallengeTextInfo.start(duration)}, so the body was a bare
 * {@code long}. {@link AntChallengeService#startChallenge} sends
 * {@code config.getDuration().toMillis()} — the monolith's own
 * {@code var duration = challengeConfiguration.getDuration().toMillis()} — rather than a
 * {@link java.time.Duration}, because a {@code Duration} has no JSON shape here and the client reads
 * millis.
 *
 * <p>Dropped, and there is nothing: the monolith sent
 * {@code ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_START, user, duration)} with no
 * other argument.
 *
 * <h2>The client listener is not ported, and the shape is already the server's</h2>
 *
 * <p>{@code beeswarm-mod-mob}'s {@code AntChallengeManager} read this. There is no {@code mod} code
 * in this port, so there is nothing to port <em>to</em> — and when a client arrives it will read
 * this record, because a {@code record} with one component is exactly what a Jackson payload class
 * is. The same position {@link dev.matswuuu.simulator.beeswarm.token.TokensRemovePayload} is in.
 */
public record AntChallengeStartPayload(long duration) {
}