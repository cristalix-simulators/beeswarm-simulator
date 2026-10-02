package dev.matswuuu.simulator.beeswarm.donate;

import dev.matswuuu.simulator.beeswarm.item.egg.BssEggDefinition;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggKind;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.donate.DonateProcessor;
import dev.matswuuu.simulator.donate.PurchaseData;
import dev.matswuuu.simulator.game.GameObjectService;

import java.util.Objects;

/**
 * Grants a bought certain egg, immediately. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.donate.listener.PlayerSucceedDonateBeeEventListener}, whose body was
 *
 * <pre>
 *     if (itemProperties.getCategory() != TransactionCategory.PET) return;
 *     var eggName = event.getItemKey();
 *     if (!gamePlayer.getPurchasedDonateItems().contains(eggName)) {
 *         gamePlayer.getPurchasedDonateItems().add(eggName);
 *         playerService.addItem(gamePlayer, eggName, 1);
 *     }
 *     switch (eggName) {
 *         case "certain-egg-love"   -&gt; gamePlayer.getQuests().raiseCompletedQuestAmount("cupid");
 *         case "certain-egg-easter" -&gt; gamePlayer.getQuests().raiseCompletedQuestAmount("easter-bunny");
 *     }
 * </pre>
 *
 * <p>on {@code PlayerSucceedDonateEvent}.
 *
 * <h2>Why it exists when {@link BssItemDonateProcessor} would already grant an egg</h2>
 *
 * <p>Because a {@code certain-egg-bear} <em>is</em> a {@link BssEggDefinition} of kind
 * {@link BssEggKind#CERTAIN}, so the item processor's own rule would claim it and the two would both
 * claim the same product. {@code DonateService.getDonateProcessor} takes
 * {@code findFirst()} over a {@code HashSet}, so which one ran would be dispatch order. This class
 * exists so the item processor can exclude eggs outright
 * ({@link BssItemDonateProcessor#supports}'s fourth exclusion), and so the split is by egg kind
 * rather than by category — the monolith's category test is a {@code ru.cristalix.core} enum and is
 * not reachable from a test here; see that class's javadoc for the whole argument.
 *
 * <h2>Two lines of the monolith are gone, and named</h2>
 *
 * <ul>
 *   <li><b>The duplicate guard.</b> {@code if (!purchasedDonateItems.contains(eggName))} stopped a
 *       second purchase handing over a second egg. On this platform
 *       {@code DonateService.processPurchase} merges {@code id -&gt; count} into
 *       {@code SimulatorPlayer.getPurchasedDonate()} itself, so the id is recorded whether or not
 *       this runs — and the inventory is the grant. Nothing about the purchase is idempotent here,
 *       and a second purchase <em>should</em> hand over a second egg: the shipped price tier is
 *       {@code 1}, so the only way to buy one twice is to buy it twice.</li>
 *   <li><b>The two quest bumps.</b> {@code raiseCompletedQuestAmount("cupid")} and
 *       {@code ("easter-bunny")} incremented a per-quest-kind completion counter that certain quests
 *       read, so buying the love egg advanced the Cupid quest line and the easter egg the Easter-bunny
 *       line. There is nothing to bump: this repository has no quest subsystem — {@code quest/} holds
 *       {@link dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge} and the leaderboard
 *       writers, and {@code dev.matswuuu.simulator.beeswarm.quest} has no quest service at all. The
 *       quest wave owns those two lines, and this slice records them rather than dropping them
 *       silently.</li>
 * </ul>
 *
 * <h2>What the eggs are</h2>
 *
 * <p>{@link BssEggDefinition#certainEggName(String)} is the monolith's
 * {@code CERTAIN_EGG_NAME_PATTERN} verbatim — {@code "certain-egg-%s"} — and {@code bear},
 * {@code love} and {@code easter} are three of the thirty-seven bee types in {@code bee.yml}, so the
 * ids the catalogue sells are the generated eggs' own names and resolve through the same
 * {@link GameObjectService} everything else does. {@code BssEggHatchService} is what they are for,
 * and the egg slice proved that path live.
 */
public class BssCertainEggDonateProcessor implements DonateProcessor<BeeSwarmPlayer, Void> {

    private final GameObjectService gameObjectService;
    private final BeeSwarmPlayerService playerService;

    public BssCertainEggDonateProcessor(GameObjectService gameObjectService,
                                        BeeSwarmPlayerService playerService) {
        this.gameObjectService = Objects.requireNonNull(gameObjectService, "gameObjectService");
        this.playerService = Objects.requireNonNull(playerService, "playerService");
    }

    /**
     * A {@link BssEggDefinition} of kind {@link BssEggKind#CERTAIN}, which is the whole of the
     * monolith's {@code category == PET} filter once the egg kinds are separated.
     *
     * <p>A {@link BssEggKind#RANDOM} egg — {@code basic-egg}, {@code silver-egg}, {@code gold-egg},
     * {@code diamond-egg} — is <b>not</b> claimed: the monolith's menu never sold one, and
     * {@link BssItemDonateProcessor} is the right owner if a catalogue ever does.
     */
    @Override
    public boolean supports(BeeSwarmPlayer player, PurchaseData<Void> purchaseData) {
        return gameObjectService.getDefinition(purchaseData.id())
                .filter(BssEggDefinition.class::isInstance)
                .map(BssEggDefinition.class::cast)
                .filter(egg -> egg.getKind() == BssEggKind.CERTAIN)
                .isPresent();
    }

    @Override
    public void process(BeeSwarmPlayer player, PurchaseData<Void> purchaseData) {
        BssDonateItems.grant(playerService, gameObjectService, player,
                purchaseData.id(), purchaseData.count());
    }

}
