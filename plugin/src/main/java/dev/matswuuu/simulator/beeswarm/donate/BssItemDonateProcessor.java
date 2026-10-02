package dev.matswuuu.simulator.beeswarm.donate;

import dev.matswuuu.simulator.beeswarm.item.egg.BssEggDefinition;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggKind;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.donate.DonateProcessor;
import dev.matswuuu.simulator.donate.PurchaseData;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.awakening.config.AwakeningProtectionCatalystDefinition;
import dev.matswuuu.simulator.game.booster.config.BoosterItemDefinition;
import dev.matswuuu.simulator.game.perk.config.PerkDefinition;
import dev.matswuuu.simulator.game.perk.config.VipPerkDefinition;

import java.util.Objects;

/**
 * Grants a bought item by name, immediately. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.donate.listener.PlayerSucceedDonateItemEventListener}, whose whole
 * body was
 *
 * <pre>
 *     if (itemProperties.getCategory() != TransactionCategory.GAME_ITEM) return;
 *     var itemKey = event.getItemKey();
 *     if (itemService.itemExists(itemKey)) {
 *         playerService.addItem(gamePlayer, itemKey, event.getAmount());
 *     }
 * </pre>
 *
 * <p>on {@code PlayerSucceedDonateEvent}. {@code itemService.itemExists(itemKey)} is exactly "the
 * bought id resolves through the game's own item registry", which on this platform is
 * {@link GameObjectService#getDefinition(String)}.
 *
 * <h2>Why the platform needs this at all</h2>
 *
 * <p>Because {@code DonateService.getDonateProcessor} throws
 * {@code IllegalStateException("No donate processor found for %s")} when nothing claims a product,
 * and of simulator-core's eleven processors — {@code Bundle}, {@code LootBox}, {@code Pet},
 * {@code Rezonit}, {@code AwakeningProtectionCatalyst}, {@code Event}, {@code CargoModule},
 * {@code Vip}, {@code GameObjectSorter}, {@code ResetRebirthTalentTree}, {@code Booster} — only two
 * claim by definition lookup, and both claim a <em>type</em>: a {@link BoosterItemDefinition} or an
 * {@link AwakeningProtectionCatalystDefinition}. Nothing claims a special item or a modifier crate,
 * so {@code magic-bean} and {@code red-modifier-legendary-lootbox} were unbuyable.
 *
 * <p><b>Worth being exact about what that costs the player</b>, because the perk slice recorded it
 * more severely and this build is better than that: {@code proceedPurchase} calls
 * {@code getDonateProcessor} <em>before</em> {@code invoiceService.bill}, so an unclaimed product
 * throws out of {@code BuyDonateProductPayloadListener.onMessage} with nothing billed, nothing
 * recorded in {@code purchasedDonate}, and no response packet sent to the client. It is loud and
 * free, not a charge with no goods. (Verified against the resolved plugin jar's
 * {@code processPurchase} and {@code proceedPurchase} bytecode in this slice's report.)
 *
 * <h2>Why {@code supports} excludes four definition classes rather than one</h2>
 *
 * <p>{@code DonateService.getDonateProcessor} is
 * {@code donateProcessors.stream().filter(supports).findFirst().orElseThrow(...)} over a
 * {@code Set<DonateProcessor<?,?>>} — a {@code HashSet}, so the order is not the registration order
 * and two claimants make dispatch <em>dispatch order</em> rather than intent. Every other claimant
 * therefore has to be excluded here, and each exclusion is that claimant's own filter, copied rather
 * than paraphrased:
 *
 * <ul>
 *   <li>{@link BoosterItemDefinition} — {@code BoosterDonateProcessor.supports}, verbatim. It also
 *       calls {@code setQuantity(count)}, so letting it win is harmless and letting it lose is not:
 *       a booster that arrived through here would carry its definition's default quantity.</li>
 *   <li>{@link AwakeningProtectionCatalystDefinition} —
 *       {@code AwakeningProtectionCatalystDonateProcessor.supports}, verbatim, same
 *       {@code setQuantity} argument.</li>
 *   <li>{@link PerkDefinition} and {@link VipPerkDefinition} —
 *       {@code BssPerkDonateProcessor} takes the plain class by exact equality and
 *       {@code VipDonateProcessor} claims the VIP periods, so both are excluded. Neither is a
 *       product in the shipped catalogue; the exclusion is what makes that stay true if one is
 *       added.</li>
 *   <li>a {@link BssEggDefinition} of {@link BssEggKind#CERTAIN} —
 *       {@link BssCertainEggDonateProcessor}, which is this processor's sibling and exists precisely
 *       so this one does not have to know about eggs.</li>
 * </ul>
 *
 * <h2>Why the category is not part of the test</h2>
 *
 * <p>The monolith filtered on {@code TransactionCategory.GAME_ITEM}, and
 * {@code DonateProductProperties.category} is a {@code ru.cristalix.core.invoice.TransactionCategory}
 * — an enum in {@code ru.cristalix.core:bukkit-api}, which is a <b>provided</b> dependency: on this
 * project's {@code compileClasspath}, absent from {@code runtimeClasspath}, absent from the test
 * classpath, and forbidden there by a standing constraint. Naming it in a class a test loads would
 * make the rule untestable in this repository, and an untested dispatch rule in an unordered set is
 * the exact hazard this class exists to remove. The four definition classes above say the same thing
 * more precisely, and they are all loadable in a test.
 *
 * <h2>What it does not port</h2>
 *
 * <p>Nothing beyond the grant. The monolith's {@code ItemService.addItem} checked the player's limit
 * and sent "item limit reached" instead of adding; this platform's {@code addItem} does exactly that
 * check and sends that message, so the behaviour is the platform's and is not duplicated here.
 */
public class BssItemDonateProcessor implements DonateProcessor<BeeSwarmPlayer, Void> {

    private final GameObjectService gameObjectService;
    private final BeeSwarmPlayerService playerService;

    public BssItemDonateProcessor(GameObjectService gameObjectService,
                                  BeeSwarmPlayerService playerService) {
        this.gameObjectService = Objects.requireNonNull(gameObjectService, "gameObjectService");
        this.playerService = Objects.requireNonNull(playerService, "playerService");
    }

    /**
     * The monolith's {@code category == GAME_ITEM && itemService.itemExists(itemKey)}, restated as
     * the four definition classes another processor already owns.
     *
     * <p>Must be pure and side-effect free: {@code DonateService} probes every processor with it
     * before billing, and again in {@code processPurchase}.
     */
    @Override
    public boolean supports(BeeSwarmPlayer player, PurchaseData<Void> purchaseData) {
        return gameObjectService.getDefinition(purchaseData.id())
                .filter(BssItemDonateProcessor::isThisProcessors)
                .isPresent();
    }

    /**
     * {@code true} for a definition no other registered processor claims.
     *
     * <p>{@code BssEggKind.CERTAIN} rather than "any egg": the platform's own {@code LootBox} and
     * {@code Pet} processors do not claim eggs, but {@link BssCertainEggDonateProcessor} does, and a
     * base egg such as {@code basic-egg} is nobody's business.
     */
    private static boolean isThisProcessors(GameObjectDefinition<?> definition) {
        if (definition instanceof BoosterItemDefinition
                || definition instanceof AwakeningProtectionCatalystDefinition
                || definition instanceof PerkDefinition
                || definition instanceof VipPerkDefinition) {
            return false;
        }
        return !(definition instanceof BssEggDefinition egg) || egg.getKind() != BssEggKind.CERTAIN;
    }

    /**
     * The grant.
     *
     * <p>No state is written here on purpose, and that is the platform's decision rather than an
     * omission: {@code DonateService.processPurchase} merges the id into
     * {@code SimulatorPlayer.getPurchasedDonate()} itself, immediately before calling this, and the
     * inventory is the thing {@link BssDonateItems} writes. The monolith's listeners had to do the
     * recording because its own event bus handed them a bare id.
     */
    @Override
    public void process(BeeSwarmPlayer player, PurchaseData<Void> purchaseData) {
        BssDonateItems.grant(playerService, gameObjectService, player,
                purchaseData.id(), purchaseData.count());
    }

}
