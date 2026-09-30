package dev.matswuuu.simulator.beeswarm.shop;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.shop.ShopProduct;
import dev.matswuuu.simulator.shop.handler.ShopHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * The one line of Beeswarm Java the shop needs, and the whole of the grant half.
 *
 * <h2>The platform owns the shop; this owns nothing but the item landing</h2>
 *
 * <p>{@code ShopService} already parses {@code simulator.shop}, checks a purchase limit, checks the
 * player's balance with {@code SimulatorPlayerService.hasEnoughItems}, records the purchase in
 * {@code PlayerShopStore}, takes the price, fires {@code BuyShopProductRequirement} and notifies the
 * player. {@code ShopMenu} already serves the payload and reopens the menu. All of it is built by
 * {@code SimulatorModule}, none of it is Beeswarm's to write, and none of it was written here.
 *
 * <p>What the platform does <b>not</b> own is the last step: {@code ShopService.buy} walks a
 * {@code Set<ShopHandler<?>>} it was never given, and if none of them claims the product it throws
 * {@code IllegalStateException("No shop handler proceed purchase")}. {@code registerShopHandler} is
 * called from nowhere in simulator-core — verified against the resolved
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar at sha1-prefix
 * {@code 2e5ab3c4d0c597f755d33601ac94df8210c7342f}, published 2026-09-30 22:16, and not merely
 * against its source tree. So without this class the shop is a menu that takes money and hands over
 * nothing, and throws while doing it.
 *
 * <h2>A fresh instance per purchase, never the product's own object</h2>
 *
 * <p>{@code ShopService.init} creates each product's {@code GameObject} <b>once</b>, at boot, and
 * hands the same instance to every buyer. Granting that instance would put one object into every
 * player's inventory in the server. That is survivable for a tool or a piece of armour — they hold
 * config and are read-only as far as {@code StatHolder.getStatValue} is concerned — and it is
 * exactly the thing that would destroy a {@code BssAmulet}, whose buffs are rolled per instance and
 * whose {@code IdentifiableGameObject} id is meant to differ per owner. So this asks
 * {@link GameObjectService#create(String)} for a new one per purchase, keyed by the prototype's
 * name. The cost is one factory call; the alternative is a shop that can only ever sell singletons
 * safely, by accident and with nothing recording the accident.
 *
 * <p>Creating it also keeps the item <b>normalised</b>. A tool read out of the shop has already been
 * through {@code ToolItemFactory.create} — the prototype came from the same factory — so its buffs
 * are enriched and its display name is resolved, which is what stops
 * {@code Stat.getWithName()} rendering {@code "null +800"} on the tooltip.
 *
 * <h2>{@code quantity} is a loop, because the inventory is the thing that decides what a unit is</h2>
 *
 * <p>{@code ShopProductDefinition.quantity} defaults to {@code BigNumber(1)}, and
 * {@code SimulatorPlayerInventory.addItem} has two branches: a {@code CountableItem} merges into an
 * existing stack by {@code GameObject.getStackKey()} — which defaults to the name — and anything
 * else is appended. Adding a countable prototype once per unit therefore leaves a stack of N, and
 * adding a non-countable one once per unit leaves N objects. Neither is this class's decision to
 * make, and pretending otherwise by setting a quantity on the item would be: it would take the
 * non-countable branch out of the platform's hands. So the loop is one {@code addItem} per unit and
 * the platform decides what that means.
 *
 * <p><b>No shipped product has a quantity other than 1</b> — the monolith's tools and armour are
 * singletons, which {@code BssItem} documents — so the loop is the general case made correct rather
 * than a branch anything currently takes.
 *
 * <h2>{@code false} means "not granted", and the platform turns that into a throw</h2>
 *
 * <p>{@link SimulatorPlayerService#addItem} returns {@code false} for exactly one reason: the
 * inventory is at its limit for that item's type, having already told the player so. Returning
 * {@code false} is the honest answer, and with a single registered handler it is also the last
 * answer — {@code ShopService.buy} then throws {@code IllegalStateException} out of
 * {@code ShopMenu.buy}, and the purchase is not recorded and the price is not taken. That is the
 * right failure: a full inventory costs the player a log line, not their honey. A handler that
 * returned {@code true} regardless would take the money and grant nothing, which is the defect class
 * this project has been bitten by repeatedly.
 *
 * <p><b>The cast to {@link BeeSwarmPlayer} is unchecked upstream and unchecked here.</b>
 * {@code ShopService.buy} is declared {@code ShopHandler<?>} and called through a raw type, so a
 * player of any other type would arrive as a {@code ClassCastException} at the first call. There is
 * exactly one {@code SimulatorPlayer} subclass in this plugin, and the platform has no way to hold
 * two, so this is stated rather than defended against.
 *
 * <h2>No stat is granted here, and that is why this class grants no stat</h2>
 *
 * <p>{@code Stat.canMerge} compares {@code getClass()}, so a {@code PercentStat} granted for a stat
 * {@code simulator.stat} declares {@code flat} is dropped with no exception and no log. The shop is
 * not exposed to that: {@code ShopProductDefinition} holds a {@code GameObject} name and a resource
 * price and no stat at all, and a tool or a piece of armour arrives already carrying buffs that its
 * own catalogue typed against {@code simulator.stat}. {@code configs/shop.yml} therefore adds
 * nothing to {@code ConfigResourcesTest}'s stat-referencing prefixes, and
 * {@code BssShopTest.theShopGrantsNoStatAndSoIsNotAStatReferencingPrefix} says so.
 *
 * <h2>Not enforced: only the two equipment families are sold</h2>
 *
 * <p>{@code GameObjectService.create} accepts any registered name, so a shop entry could name an
 * aura, a pet, a perk or a booster and this handler would hand it over without a word. That is a
 * content question and the content is {@code configs/shop.yml}, which {@code BssShopTest} holds to
 * the two families the monolith's honey-priced shops actually contained — {@code BssTool} and
 * {@code BssArmor}. Narrowing here instead would be a check with nothing to check: the config is
 * rebound and revalidated on every reload, and a {@code GameObject} the shop names but no factory
 * can build fails {@code requireDefinition} inside {@code ShopService.init}, at boot, long before a
 * purchase is possible.
 */
@Slf4j
public class BssShopHandler implements ShopHandler<BeeSwarmPlayer> {

    private final GameObjectService gameObjects;
    private final BeeSwarmPlayerService playerService;

    /**
     * @param gameObjects  builds a fresh instance per purchase, rather than handing every buyer the
     *                     one {@code ShopService.init} created at boot
     * @param playerService the only public way to put an item in a player's inventory:
     *                      {@code SimulatorPlayerInventory.addItem} is package-private, and this
     *                      class is not in {@code dev.matswuuu.simulator.player}
     */
    public BssShopHandler(GameObjectService gameObjects, BeeSwarmPlayerService playerService) {
        this.gameObjects = Objects.requireNonNull(gameObjects, "gameObjects");
        this.playerService = Objects.requireNonNull(playerService, "playerService");
    }

    @Override
    public boolean proceedPurchase(BeeSwarmPlayer player, ShopProduct product) {
        String name = product.getGameObject().getName();
        BigNumber quantity = product.getQuantity();
        int units = quantity == null ? 1 : (int) Math.max(1L, quantity.toLong());

        for (int unit = 0; unit < units; unit++) {
            if (!this.playerService.addItem(player, this.gameObjects.create(name))) {
                // addItem has already sent "no room in the inventory". Returning false is what
                // keeps the price unspent; see the class comment for why the platform's throw is
                // the right thing to land on.
                log.warn("Player {} could not be given '{}' from shop product '{}' after {} of {} "
                                + "unit(s): their inventory is at its limit for that item type. No "
                                + "honey was taken.",
                        player.getId(), name, name, unit, units);
                return false;
            }
        }
        return true;
    }

}
