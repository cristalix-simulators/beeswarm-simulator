package dev.matswuuu.simulator.beeswarm.challenge.ant;

/**
 * The body of {@code bss:ant-chl-data-upd}: the two numbers the client's HUD shows, once a second.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#ANT_CHALLENGE_DATA_UPDATE} is
 * {@code "bss:ant-chl-data-upd"}, frozen in {@code commons} — note the abbreviated {@code upd}, which
 * is the monolith's own string and is not this slice's to tidy. Its constant was
 * {@code MessageChannel.ANT_CHALLENGE_DATA_UPDATE}.
 *
 * <h2>Where the send comes from, and its one-second period</h2>
 *
 * <p>This is the monolith's {@code AntChallengeInfoUpdateScheduled}, folded onto
 * {@link AntChallengeService#tick()} for the reason {@code FieldService.removeExpiredStates} and
 * {@code SproutService.tick} were folded onto their services: there is no handler registry to fill,
 * because the whole of that task is "for each active challenge, is it still running and still in the
 * arena, and if so tell the client where it stands". {@link AntChallengeService#PERIOD_TICKS} is 20,
 * which is the monolith's {@code @Scheduled(fixedRate = 1, TimeUnit.SECONDS)} unchanged.
 *
 * <h2>{@code score} is always zero on a live server today, and it is not dead</h2>
 *
 * <p>Its one writer is {@code GamePlayerDefeatEnemyMobAntChallengeEventListener}, which is not
 * ported: it hangs off {@code UserDefeatEnemyMobEvent} and nothing on this platform can produce a
 * mob death. So the number travels and is always {@code 0}. It is carried anyway because it is the
 * reward table's band — {@link AntChallengeService#rollRewards(int)} reads it to pick what finishing
 * pays — and because a field with no reader is a slot nothing fills, while a <em>payload component</em>
 * with a live reader on the server side is a wire field a client is already coded to read.
 *
 * <h2>The two widths are the monolith's</h2>
 *
 * <p>Its mod handler read {@code data.readInt()} then {@code data.readLong()}, so the wire order is
 * score-then-collected and the widths are 4 and 8:
 * {@code ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_DATA_UPDATE, player,
 * data.getScore(), data.getCollected());}. {@link PlayerAntChallengeData#getScore()} is an
 * {@code int} and {@link PlayerAntChallengeData#getCollected()} is a {@code long}, which is where
 * those widths come from.
 */
public record AntChallengeDataUpdatePayload(int score, long collected) {
}