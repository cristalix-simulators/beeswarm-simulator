package dev.matswuuu.simulator.beeswarm.challenge.ant;

/**
 * The body of {@code bss:ant-chl-new-round}: which round just opened, and what it wants.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#ANT_CHALLENGE_NEW_ROUND} is
 * {@code "bss:ant-chl-new-round"}, frozen in {@code commons}. The monolith's constant was
 * {@code MessageChannel.ANT_CHALLENGE_NEW_ROUND}, the same string.
 *
 * <h2>The two widths are the monolith's, and {@code round} is an {@code int} for a reason</h2>
 *
 * <pre>{@code
 *     ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_NEW_ROUND, user,
 *             data.getRound(), data.getRequired());
 * }</pre>
 *
 * <p>Its mod handler read {@code data.readInt()} then {@code data.readLong()}, so the wire order is
 * round-then-requirement and the widths are 4 and 8. {@link PlayerAntChallengeData#getRound()} is an
 * {@code int} and {@link PlayerAntChallengeData#getRequired()} is a {@code long}, which is where those
 * widths come from rather than a choice made here — {@code getRound()} is
 * {@code rounds.size()}, a list, and {@code required} is the running sum of
 * {@link dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeConfig#getRequirementPerRound()}
 * over a five-minute run.
 *
 * <h2>It is sent before {@code ANT_CHALLENGE_START}, and the round it says is 1</h2>
 *
 * <p>{@code AntChallengeService.startChallenge} teleports the player, calls {@link
 * AntChallengeService#startRound} — which sends this — and only then sends {@link
 * AntChallengeStartPayload}. So a client's very first frame is "round 1" and its second is the
 * countdown.
 *
 * <p><b>It says round 1, not round 2, and that is not an off-by-one.</b> {@code startRound} does not
 * open a round: the challenge's record opened round one in its own constructor, and the rounds after it
 * are opened by the pollen listener when a collection fills one. {@link
 * AntChallengeService#startChallenge} reports the round that is running. A first {@code NEW_ROUND}
 * saying 2 would need the start to open a second round, which the monolith's did not.
 */
public record AntChallengeNewRoundPayload(int round, long required) {
}