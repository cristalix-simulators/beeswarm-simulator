package dev.matswuuu.simulator.beeswarm.perk;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.donate.DonateProcessor;
import dev.matswuuu.simulator.donate.PurchaseData;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.perk.PerkService;
import dev.matswuuu.simulator.game.perk.config.PerkDefinition;

import java.util.Objects;

/**
 * Grants a bought perk, immediately. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.donate.listener.PlayerSucceedDonatePerkEventListener}, which did
 *
 * <pre>
 *     if (perkService.getPerkProperties(itemKey) != null) {
 *         perkService.addPerk(gamePlayer, itemKey);
 *     }
 * </pre>
 *
 * <p>on {@code PlayerSucceedDonateEvent}. {@code PerkConfiguration} is the monolith's
 * {@code @ConfigurationProperties} bean over the same seven names this repo declares in
 * {@code configs/perk.yml}, so {@code getPerkProperties(itemKey) != null} is exactly
 * "the bought id is a configured perk" — which is what {@link #supports} answers.
 *
 * <h2>Why the platform needs this at all, when the platform has a perk service</h2>
 *
 * <p>Because {@code PerkService} only <em>reads</em> and nothing <em>hands</em>. Its first
 * built-in provider is
 *
 * <pre>
 *     simulatorPlayer.getPurchasedDonate().keySet().stream()
 *             .map(gameObjectService::getDefinition)
 *             .filter(Optional::isPresent)
 *             .map(Optional::get)
 *             .filter(definition -&gt; definition.getClass() == PerkDefinition.class)
 *             ...
 * </pre>
 *
 * <p>and {@code getPurchasedDonate} is written by
 * {@code DonateService.processPurchase}: {@code getPurchasedDonate().merge(id, count, sum)}
 * then {@code processor.process(...)}. So the perk does eventually appear — but only on the
 * player's <em>next</em> {@code initializePerks}, and only if the purchase got that far.
 *
 * <p>It does not, without this class. {@code DonateService.getDonateProcessor} throws
 * {@code IllegalStateException("No donate processor found for %s")} when nothing claims the
 * product, and {@code SimulatorModule} registers eleven processors — {@code Bundle},
 * {@code LootBox}, {@code Pet}, {@code Rezonit}, {@code AwakeningProtectionCatalyst},
 * {@code Event}, {@code CargoModule}, {@code Vip}, {@code GameObjectSorter},
 * {@code ResetRebirthTalentTree}, {@code Booster} — <b>none of which claims a perk name</b>.
 * So a purchase of {@code double_pollen} is billed, merged into {@code purchasedDonate}, and
 * then throws: the player is charged, is told "Не удалось выдать товар", and does not get the
 * perk until they reconnect. That is the same "worked on the server, invisible in review" shape
 * as the shop slice's missing {@code ShopHandler}.
 *
 * <h2>Why the exact-class filter, and why it is the platform's own</h2>
 *
 * <p>{@link #supports} uses {@code definition.getClass() == PerkDefinition.class} rather than
 * {@code instanceof}, and that is deliberate rather than pedantic: it is the <em>same</em>
 * filter {@code PerkService}'s purchased-donate provider applies, so the two agree on exactly
 * which definitions are purchasable perks. {@code instanceof} would also claim
 * {@code VipPerkDefinition}, whose {@code vip-perk} entry the platform grants through its
 * separate VIP provider and through {@code VipDonateProcessor} — so a VIP purchase could be
 * handled twice. The processors are a {@code HashSet} and {@code getDonateProcessor} takes the
 * first match, so a narrow {@code supports} is the only thing keeping dispatch unambiguous.
 *
 * <h2>Why {@code playerService.initializeInventory} is NOT called here</h2>
 *
 * <p>It is {@code CargoModuleDonateProcessor}'s, for {@code cargo-module}, and it is keyed on
 * {@code hasPerk(CargoModuleDonateProcessor.ID)}. Calling it from a perk purchase would be a
 * no-op today for two independent reasons — {@code simulator.player.cargoModuleLimits} is
 * empty, and the branch is gated on a different perk than the seven — so the call would be
 * noise. {@code configs/perk.yml} records that the monolith's {@code amulet-storage} (50) and
 * {@code modifier-storage} (300) are the values that belong in that map, and that the item wave
 * is where they land.
 *
 * <p>No i18n layer here and no notification: the platform's {@code DonateService} already
 * sends "§aПокупка прошла успешна!" to every processor's {@code process}, so the monolith's
 * listener had no message of its own to port either.
 *
 * <h2>Why the type parameter is {@link BeeSwarmPlayer} and not {@code SimulatorPlayer}</h2>
 *
 * <p>Changed by the donate slice, which needed all four of this project's processors in one list to
 * assert that every shipped product is claimed by exactly one of them — and {@code
 * DonateProcessor<SimulatorPlayer, Void>} and {@code DonateProcessor<BeeSwarmPlayer, Void>} have no
 * common supertype that can still be invoked with a player. This processor does not use the
 * narrower type; the three item/currency/egg processors beside it cannot compile without it, because
 * {@code BeeSwarmPlayerService.addItem} takes a {@code BeeSwarmPlayer}. It is a declaration, not a
 * cast, and the platform erases it anyway: {@code DonateService.getDonateProcessor} returns a raw
 * {@code DonateProcessor} and calls {@code process} through it.
 */
public class BssPerkDonateProcessor implements DonateProcessor<BeeSwarmPlayer, Void> {

    private final GameObjectService gameObjectService;
    private final PerkService perkService;

    public BssPerkDonateProcessor(GameObjectService gameObjectService, PerkService perkService) {
        this.gameObjectService = Objects.requireNonNull(gameObjectService, "gameObjectService");
        this.perkService = Objects.requireNonNull(perkService, "perkService");
    }

    /**
     * The monolith's {@code perkService.getPerkProperties(itemKey) != null}.
     *
     * <p>Must be pure and side-effect free — {@code DonateService} probes every processor with
     * it before billing, and again in {@code processPurchase} after.
     */
    @Override
    public boolean supports(BeeSwarmPlayer player, PurchaseData<Void> purchaseData) {
        return gameObjectService.getDefinition(purchaseData.id())
                .filter(definition -> definition.getClass() == PerkDefinition.class)
                .isPresent();
    }

    /**
     * Re-derive this player's perks, which is the monolith's {@code perkService.addPerk} reduced
     * to what the platform needs.
     *
     * <p>No state is written here on purpose. {@code DonateService.processPurchase} has already
     * merged the id into {@code getPurchasedDonate()} before calling {@code process}, and
     * {@code PerkService.initializePerks} clears the player's set and rebuilds it from the
     * providers — so the bought perk is in the next read whether or not this method existed, and
     * what this method buys is that the player does not have to log out and back in to see it.
     *
     * <p>The monolith's duplicate guard ({@code if (purchasedDonateItems.contains(perkName))
     * return}) needs no analogue: {@code initializePerks} is idempotent, and
     * {@code purchasedDonate} counts purchases rather than owning them.
     */
    @Override
    public void process(BeeSwarmPlayer player, PurchaseData<Void> purchaseData) {
        perkService.initializePerks(player);
    }

}
