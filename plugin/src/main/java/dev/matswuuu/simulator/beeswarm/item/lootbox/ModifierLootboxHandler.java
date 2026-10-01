package dev.matswuuu.simulator.beeswarm.item.lootbox;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.UseItemHandler;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * Opening a modifier crate: the monolith's
 * {@code dev.matswuuu.beeswarm.item.lootbox.PlayerUseLootboxEventListener}, which did exactly this —
 * {@code rewardService.reward(gamePlayer, <a message>, <a title>, item.getRewards())} — and nothing
 * else. The class is thirty-one lines of handler for a five-line monolith component.
 *
 * <h2>The channel is the platform's, and no channel was added</h2>
 *
 * <p>{@link UseItemHandler#getChannel()} is the hard-coded constant {@code "sim:use-item"} — a
 * {@code ldc} in the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar, not a method
 * a subclass can influence. The monolith's listener was a Spring
 * {@code @GenericEventHandler} on {@code UserActivateUsableItemEvent}, which the platform replaced
 * with exactly this; the frozen {@code BssChannel.USE_ITEMS = "bss:use-items"} has no server-side
 * listener and is not what a subclass of this handler listens on. Same conclusion as the special-item
 * and booster slices, and {@code configs/README.md} already records it.
 *
 * <p><b>What a client presses is still Wave 3.</b> The {@code mod} module is a twelve-line entrypoint
 * and sends nothing either way, so the server half is complete and reachable the moment a client
 * exists — the shape {@code UseBoosterItemHandler} already has.
 *
 * <h2>What the platform owns and this borrows</h2>
 *
 * <p>{@code LootBoxService.roll} picks its winner with
 * {@link WeightedRandomPicker} and then {@code gameObjectService.create}s it. So does this, and
 * neither the pick nor the grant is reimplemented: {@code WeightedRandomPicker} normalises by the
 * total probability, which is what makes the flattened table in
 * {@link dev.matswuuu.simulator.beeswarm.item.lootbox.config.BssModifierLootboxConfig} exact, and
 * {@code create} is what rolls the modifier's stats.
 *
 * <p><b>What is deliberately not borrowed: the price and the requirement.</b> {@code roll} charges
 * {@code lootBox.getPrice(count)} through a currency adapter and fires
 * {@code OpenLootBoxRequirement}. A crate is paid for by holding it and has no requirement in the
 * monolith, so reproducing either would be a new charge for an item the player already bought. That
 * is a stated difference, not an oversight.
 *
 * <h2>The return value is the quantity <b>consumed</b>, and it is not always one</h2>
 *
 * <p>{@code UseItemHandler.onMessage} reads {@code BigNumber consumed = onUseItem(...)} and hands it
 * to {@code takeItem}, so zero means "refused, take nothing". Two refusals, both logged:
 *
 * <ul>
 *   <li><b>A crate with no rewards.</b> Unreachable from the shipped config —
 *       {@link dev.matswuuu.simulator.beeswarm.item.lootbox.config.BssModifierLootboxConfig#getDefinitions()}
 *       puts {@code @NotEmpty} on every table and refuses a tier with no probabilities — but
 *       reachable from a crate built before this slice's normalize ran, since
 *       {@code BssModifierLootboxDocument} does not persist the table. A {@code WeightedRandomPicker}
 *       over an empty map has a total probability of zero and picks nothing.</li>
 *   <li><b>A full inventory.</b> {@link BssModifierService#grant} rolls first and only then places, so
 *       the roll was made and is discarded; answering zero rather than consuming the crate is what
 *       stops a player losing a crate to a full bag. The roll being wasted is the cost, and it is the
 *       right trade: the alternative is a consumed crate and no modifier.</li>
 * </ul>
 */
@Slf4j
public class ModifierLootboxHandler extends UseItemHandler<BeeSwarmPlayer, BssModifierLootbox> {

    private final BssModifierService modifierService;

    public ModifierLootboxHandler(SimulatorPlayerService<BeeSwarmPlayer> playerService,
                                  MessageService messageService,
                                  BssModifierService modifierService) {
        super(playerService, messageService);
        this.modifierService = modifierService;
    }

    /**
     * One press, one crate, one modifier.
     *
     * <p>The monolith fired {@code UserActivateUsableItemEvent} once per unit of stack
     * ({@code UsableItemService.useItem} looped {@code min(amount, 10)} times), so pressing "use" on a
     * stack of three opened three crates. {@code UseItemHandler} calls this <b>once</b> with the whole
     * requested quantity, and the monolith's crate handler did not care about the quantity at all —
     * it rewarded once per event. So exactly one crate is opened here whatever the client asked for,
     * and the count the client should press is Wave 3's problem to send.
     */
    @Override
    protected BigNumber onUseItem(BeeSwarmPlayer player, BssModifierLootbox item, BigNumber quantity) {
        if (item.getRewards() == null || item.getRewards().isEmpty()) {
            log.warn("Player {} opened the modifier crate '{}', whose drop table is empty, so no "
                            + "modifier could be rolled and the crate was not consumed. The table is "
                            + "config: SimulatorPlayerInitializer.initializeData normalises every "
                            + "inventory object on login, so this means the crate's definition is "
                            + "absent from simulator.beeswarm.item.lootbox.",
                    player.getId(), item.getName());
            return BigNumber.ZERO;
        }

        // The platform's picker, over the crate's own table. Constructed per press because it
        // snapshots the weights into a Map and a crate's table does not change while a player opens
        // it - so a cached picker would be a cache with nothing to invalidate.
        ModifierLootboxReward rolled = new WeightedRandomPicker<>(item.getRewards(),
                ModifierLootboxReward::getProbability).pick();
        if (rolled == null) {
            // Unreachable while the table is non-empty and every probability is @Positive: a picker
            // over a non-empty map with a positive total always returns an entry. Guarded anyway
            // because the alternative is a NullPointerException on a player's press, and a crate that
            // silently consumes itself is the cheaper failure.
            log.warn("Player {} opened the modifier crate '{}' and the picker returned nothing from a "
                            + "table of {} entries, so the crate was not consumed.",
                    player.getId(), item.getName(), item.getRewards().size());
            return BigNumber.ZERO;
        }

        Optional<BssStatItemModifier> granted = modifierService.grant(player, rolled.getGameObjectId());
        if (granted.isEmpty()) {
            log.warn("Player {} opened the modifier crate '{}', which rolled '{}', and the modifier "
                            + "did not fit in the inventory. The crate was not consumed.",
                    player.getId(), item.getName(), rolled.getGameObjectId());
            return BigNumber.ZERO;
        }
        return BssModifierLootbox.one();
    }

}