package dev.matswuuu.simulator.beeswarm.challenge.ant;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.user.PollenCollection;

import java.util.function.Consumer;

/**
 * The ant challenge's half of a pollen collection: pollen taken on the arena counts toward the round
 * requirement instead of the player's bank. The monolith's
 * {@code dev.matswuuu.beeswarm.challenge.ant.listener.GamePlayerCollectPollenAntChallengeEventListener},
 * flattened into a {@link Consumer} of
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenCollection} — the fourth listener on
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager#setCollectionListeners}.
 *
 * <h2>Why this is a consumer and not a Bukkit listener</h2>
 *
 * <p>The monolith hung this off {@code PlayerCollectPollenEvent}, a <b>cancellable</b> event fired
 * from inside {@code PollenManager.collectPollen} between the second capacity clamp and the payout.
 * This platform has no event bus and no veto: {@code notifyCollectionListeners} returns nothing, the
 * funnel never consults a listener, and a listener that throws is logged rather than propagated.
 *
 * <p>Those three properties are what make the port possible, and all three were the point of slice 50:
 * {@code PollenCollection}'s javadoc says the cancellation hook is gone <em>and where that is decided</em>,
 * and {@code PollenManagerNotificationTest} pins the payout over raw {@code double} bits with a listener
 * attached.
 *
 * <h2>The filter, and why resolving the field twice is not waste</h2>
 *
 * <p>The monolith's first line was
 * {@code if (!event.getField().getName().equals(challengeField.getName())) return;}, reading the field
 * off the event — a member {@code PollenCollection} does not carry, precisely because only two of its
 * seven listeners needed it. This one does, so it resolves the field itself through
 * {@link FieldService#getField(dev.matswuuu.simulator.beeswarm.field.FlowerBlock)}, which is the
 * resolution {@code PollenCollection}'s javadoc predicted for exactly this case and which
 * {@code SproutCollectPollenListener} already uses. {@code FieldService} is already the funnel's
 * collaborator and already indexed by block, so nothing here is a second copy of anything.
 *
 * <p>What it checks is the field's <b>name</b> against
 * {@link AntChallengeService#ARENA_FIELD_NAME}, not its colour or a flag. That is the monolith's
 * comparison, and it is the right one: {@code ant} is the only {@code INFINITIVE} field, so a name
 * test and an "is this an arena" test would agree today — but a name test is what the config names and
 * what a second arena would be added by.
 *
 * <h2>Nothing here cancels anything, and that is not a loss — it is a duplicate</h2>
 *
 * <p>The monolith's {@code event.setCancelled(true)} ran on the arena <em>before</em> the
 * {@code data == null} check, so pollen collected on the arena was never the player's, whether or not
 * a challenge was running. Here that is already true and has been since slice 9: {@code ant} is the one
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldColor#INFINITIVE} field, its flowers are
 * {@link dev.matswuuu.simulator.beeswarm.field.InfinitiveFlowerBlock}s, and {@code PollenManager}'s
 * {@code remaining >= 1 && !infinitive} guard means the post-conversion remainder is never added to the
 * player. See {@link AntChallengeService}'s class comment for the one consequence that did not survive —
 * an arena trip now counts as an accepted collection, so it fires the flame and bubble gather listeners.
 *
 * <p>A collection on any <em>other</em> field reaches this and returns, having already banked pollen,
 * honey and a sprout exactly as it would with no listener installed. That is
 * {@code PollenManagerNotificationTest.theRealFourListenerChainPaysExactlyWhatNoListenerPays}, and the
 * bit-exact assertion in this slice runs over raw {@code double} bits of the player's pollen and honey
 * and of the flower's value.
 */
public class AntChallengePollenListener implements Consumer<PollenCollection> {

    private final FieldService fieldService;
    private final AntChallengeService service;

    /**
     * @param fieldService the same catalogue the funnel resolves its own field through, so the
     *                     "which field" answer cannot disagree with the payout's
     * @param service      the challenge registry. Held rather than a callback into
     *                     {@link #endChallenge} or the like because the service is what owns the round
     *                     lock, and a listener that opened rounds on its own would be the second place
     *                     a round could be started from
     */
    public AntChallengePollenListener(FieldService fieldService, AntChallengeService service) {
        this.fieldService = java.util.Objects.requireNonNull(fieldService, "fieldService");
        this.service = java.util.Objects.requireNonNull(service, "service");
    }

    /**
     * Banks the trip toward the round requirement, or does nothing off the arena or with no challenge
     * running.
     *
     * <p>{@link PollenCollection#pollen()} is the trip's worth <b>before</b> the conversion chain, which
     * is what the monolith's {@code event.getPollen()} carried ({@code notConvertedPollen}). On the arena
     * it does not matter much — an {@code INFINITIVE} flower pays no pollen, so the pre- and
     * post-conversion numbers are the same trip either way — but it is the same number the monolith fed
     * the requirement, and it is the one {@code PollenCollection} was widened to carry.
     */
    @Override
    public void accept(PollenCollection collected) {
        Field field = this.fieldService.getField(collected.flowerBlock());
        if (field == null || !AntChallengeService.ARENA_FIELD_NAME.equals(field.getName())) {
            return;
        }
        this.service.collectPollen(collected.player(), collected.pollen());
    }

}