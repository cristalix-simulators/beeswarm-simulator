package dev.matswuuu.simulator.beeswarm.field.sprout;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.user.PollenCollection;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Pours a player's pollen collection into the sprout on the field they collected from. The
 * monolith's {@code dev.matswuuu.beeswarm.field.sprout.listener.GamePlayerCollectPollenSproutListener},
 * four lines, as a {@link Consumer} instead of a Bukkit listener.
 *
 * <pre>{@code
 *     @GenericEventHandler
 *     public void onUserCollectPollen(PlayerCollectPollenEvent event) {
 *         var sprout = event.getField().getSprout();
 *         if (sprout != null) {
 *             var playerId = event.getGamePlayer().getId();
 *             var pollen = (long) event.getPollen();
 *             sprout.addCollected(playerId, pollen);
 *         }
 *     }
 * }</pre>
 *
 * <h2>The field is resolved through {@link FieldService}, because the notification does not carry one</h2>
 *
 * <p>{@link PollenCollection} is a two-component record — the player and the flower block — and it
 * <b>deliberately</b> has no field: the two listeners the passive slice ported each resolved what
 * they needed, and its javadoc says the four ability listeners that are still unported will do the
 * same. This is the first listener that genuinely needs one, so it calls
 * {@link FieldService#getField(dev.matswuuu.simulator.beeswarm.field.FlowerBlock)} — the resolution
 * the record's own comment points at — rather than the record being widened with a member two of its
 * three other readers would ignore.
 *
 * <h2>{@code (long) event.getPollen()} truncates, and the truncation is the rule</h2>
 *
 * <p>The monolith's event carried {@code notConvertedPollen}, a {@code double}, and the listener
 * narrowed it. {@link PollenCollection#pollen()} is that same {@code double} — the trip's worth
 * <em>before</em> the conversion chain, which is not what reached the player — and it is narrowed
 * the same way here.
 *
 * <p>So a sprout grows by <b>the trip worth, not by what was banked</b>, and a player whose
 * {@code INSTANT_CONVERSION} is at a half grows a sprout by the whole trip while banking half of it
 * as honey. That is the monolith's behaviour and it is not corrected: the sprout's health is a raw
 * pollen figure in the millions, so the conversion chain is not something a sprout's author would
 * have thought about, and preserving the number is the port's job.
 *
 * <p>A trip worth less than one pollen adds nothing. There is no minimum, and none is invented.
 *
 * <h2>It is a {@link Consumer} and is composed in the composition root</h2>
 *
 * <p>The same shape {@link dev.matswuuu.simulator.beeswarm.flame.FlameCollectPollenListener} and
 * {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleCollectPollenListener} take, for the same
 * reason: {@code PollenManager.setCollectionListeners} installs one composed {@code Consumer}, and a
 * listener list inside the funnel would be the second invisible place behaviour could appear from.
 * It is a class rather than a lambda in the root because it is four statements and because it has a
 * test.
 *
 * <h2>Nothing here can change what a player is paid</h2>
 *
 * <p>It reads the field and the sprout and writes the sprout. It touches neither the player's pollen
 * nor the honey nor the flower, which is the contract
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} states for a collection listener and
 * {@code PollenManagerNotificationTest} enforces from both sides — with this listener attached and
 * without it, over raw {@code double} bits.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It is reached from the pollen funnel on the main thread. It writes {@link Sprout}'s
 * {@code collectedPollen} map, which the sweep also walks, so this is not a class to call from the
 * injected {@code executor}.
 */
public final class SproutCollectPollenListener implements Consumer<PollenCollection> {

    private final FieldService fieldService;
    private final SproutService sproutService;

    public SproutCollectPollenListener(FieldService fieldService, SproutService sproutService) {
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.sproutService = Objects.requireNonNull(sproutService, "sproutService");
    }

    @Override
    public void accept(PollenCollection collected) {
        Field field = this.fieldService.getField(collected.flowerBlock());
        if (field == null || field.getSprout() == null) {
            return;
        }
        field.getSprout().addCollected(collected.player().getId(), (long) collected.pollen());
    }

}
