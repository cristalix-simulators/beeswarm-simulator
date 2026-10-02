package dev.matswuuu.simulator.beeswarm.donate;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.experimental.UtilityClass;

import java.util.Objects;

/**
 * The one place a bought item becomes an item: the monolith's
 * {@code BeeSwarmGamePlayerService.addItem(gamePlayer, itemName, amount)}, which every one of its
 * donate listeners that granted an object eventually called.
 *
 * <h2>Why it is a helper and not a method on either processor</h2>
 *
 * <p>Two processors grant an object — {@link BssItemDonateProcessor} and
 * {@link BssCertainEggDonateProcessor} — and the part they must agree on is the platform's
 * {@code CountableItem} branch, which is not a matter of taste:
 * {@code SimulatorPlayerInventory.addItem(String, GameObject)} either <em>merges</em> a
 * {@code CountableItem} into an existing stack with the same stack key, or <em>puts</em> the object
 * as a fresh entry. So for a countable item the quantity carries the whole purchase and one call
 * does it, and for a non-countable one it does not and N calls are needed. Getting that backwards
 * loses the purchase silently, which is the defect class this subsystem exists to remove.
 *
 * <h2>The non-countable branch is unreachable for the shipped catalogue, and that is stated</h2>
 *
 * <p>All three certain eggs ship with a single price tier of {@code 1}, so {@code count} is 1 and
 * the loop runs once. It is written anyway, because the alternative is a processor that silently
 * hands over one egg for a purchase of three the moment somebody adds a tier — and it stops at the
 * first refusal rather than looping to the end, because {@link SimulatorPlayerService}'s
 * {@code addItem} notifies the player itself and an N-fold refusal would send the same "no room"
 * line N times.
 *
 * <p>What is NOT here is the partial-stack limitation the shop slice recorded: this platform has no
 * way to hand out one unit out of a stack. It does not need one — a purchase grants whole objects or
 * a whole quantity, and the price table's tiers are the only counts that exist.
 *
 * <h2>Why every processor here is {@code DonateProcessor<BeeSwarmPlayer, Void>}</h2>
 *
 * <p>Because {@link BeeSwarmPlayerService} extends {@code SimulatorPlayerService<BeeSwarmPlayer>},
 * so {@code addItem} takes a {@link BeeSwarmPlayer} and the {@code SimulatorPlayer} the SPI hands
 * {@code process} will not compile against it. The alternative was a cast, which is the
 * {@code alien-simulator} shape {@code GameServices} exists to avoid, and this is
 * {@code BssShopHandler}'s precedent exactly: {@code ShopHandler<BeeSwarmPlayer>}.
 *
 * <p>Narrowing the type parameter is sound here because every {@code SimulatorPlayer} on this server
 * is built by {@code BeeSwarmPlayerFactory}, and because the platform erases it anyway:
 * {@code DonateService.getDonateProcessor} is declared to return a <b>raw</b> {@code DonateProcessor}
 * and calls {@code process} through it, so there is no second check at the dispatch site either way.
 * What the declaration buys is that a mistake is a compile error inside this repository rather than
 * a {@code ClassCastException} in production.
 */
@UtilityClass
class BssDonateItems {

    /**
     * Puts {@code count} of the definition named {@code definitionId} into {@code player}'s
     * inventory.
     *
     * <p>A fresh object per entry: {@link GameObjectService#create(String)} builds from the current
     * definition, so a {@code /sim reload} that changed the definition changes what the next
     * purchase grants. The return value of {@code addItem} is deliberately not inspected — the
     * platform's {@code addItem} already sent the player its own "§cНе осталось свободного места в
     * инвентаре" notification and logged nothing, and the monolith's own
     * {@code addItem} returned the item rather than failing, so there is nothing better to do with
     * the boolean.
     *
     * @param count the purchase count, which is a quantity for a {@link CountableItem} and a number
     *              of entries for anything else. Never zero: a count has to be a key of
     *              {@code DonateProductProperties.price}, whose key type argument is {@code @Min(1)}.
     */
    static void grant(BeeSwarmPlayerService playerService,
                      GameObjectService gameObjectService,
                      BeeSwarmPlayer player,
                      String definitionId,
                      int count) {
        Objects.requireNonNull(playerService, "playerService");
        Objects.requireNonNull(gameObjectService, "gameObjectService");
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(definitionId, "definitionId");

        GameObject item = gameObjectService.create(definitionId);
        if (item instanceof CountableItem countable) {
            // One call, and the quantity is the purchase. `addItem`'s merge is by stack key, so a
            // second purchase of the same definition lands on the same stack rather than beside it.
            countable.setQuantity(new BigNumber(count));
            playerService.addItem(player, item);
            return;
        }

        // NOT countable, so `addItem` puts a fresh entry per call and the quantity has nowhere to
        // live. BssEgg is the shipped example: BssEgg implements GameObject and not CountableItem,
        // because two rolled certain eggs of one species must stay two objects.
        for (int granted = 0; granted < count; granted++) {
            if (!playerService.addItem(player, gameObjectService.create(definitionId))) {
                return;
            }
        }
    }

}
