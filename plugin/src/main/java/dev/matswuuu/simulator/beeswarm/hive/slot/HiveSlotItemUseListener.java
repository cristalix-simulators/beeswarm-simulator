package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.message.deserializer.json.JsonMessageDeserializer;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEgg;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggHatchService;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreatFeedService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;

/**
 * "Put this item into this hive slot" — the listener on {@code bss:slot_item_use}, and the reason
 * three services that had no production caller now have one.
 *
 * <p>The monolith's {@code dev.matswuuu.beeswarm.hive.slot.listener.GamePlayerHiveSlotItemUseMessageListener}.
 *
 * <h2>This is the missing link in the core loop, and it was named as such</h2>
 *
 * <p>{@link BssEggHatchService}, {@link BssTreatFeedService} and
 * {@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService} each say in their own
 * class comment that they have no caller in production <em>because</em> an item was used by putting
 * it in a hive slot, which fired a client payload on {@code bss:slot_item_use}. That is this class.
 * Until it existed, {@link BeeSwarmPlayer#getBees()} had exactly one way to become non-empty — a test
 * seeding it by hand — so a player's bee chain could never spin and the hive could never pay.
 *
 * <h2>The Spring event bus is gone, and the three listeners became three branches</h2>
 *
 * <p>The monolith fired {@code UserUseSlotItemEvent<AbstractItem>} and let
 * {@code GamePlayerUseEggEventListener}, {@code GamePlayerUseCertainEggEventListener} and
 * {@code GamePlayerUseTreatEventListener} pick it off by generic superclass. There is no event bus on
 * this platform, and {@code BssSpecialItemHandler} already set the precedent for what replaces one:
 * collapse the event and dispatch on the item type. So {@link #use} is those three listeners, in one
 * method, with the dispatch written out.
 *
 * <p><b>The certain-egg listener and the egg listener were already one service here.</b> Both are
 * {@link BssEggHatchService}, whose own class comment names both files as its sources — the monolith's
 * {@code EggManager} and {@code CertainEggManager} differed only in how they resolved a type, and
 * {@code BssEggKind} is that difference as a config value. There is therefore one egg branch, not two.
 *
 * <h2>A jelly on this channel is a no-op, and that is the monolith's behaviour</h2>
 *
 * <p>{@link HiveSlotMenu} offers jellies in an occupied slot, so a client can send one here — and in
 * the monolith it did nothing at all. The event had three listeners and none was for
 * {@code Jelly}, so the bee was untouched and the jelly untouched. A jelly's real path is its own
 * modal's channel, {@code bss:use-jelly}, which is {@link UseJellyListener}. Preserved, with a log
 * line naming the channel that does handle it — the log is additive and costs nothing, whereas
 * quietly transforming here would be a second, unpriced way to reroll a bee.
 *
 * <h2><b>The item is not consumed, and that is the monolith's behaviour</b></h2>
 *
 * <p>This is the one thing in this class a reader should not take on trust, so the evidence is here.
 * The monolith's listener ended with:
 *
 * <pre>{@code
 *   new UserUseSlotItemEvent<>(gamePlayer, item, -amount, message.getBeeIndex(), message.getByteBuf())
 *           .callEvent();
 *   hiveSlotMenu.open(gamePlayer, message.getBeeIndex());
 * }</pre>
 *
 * <p>{@code ItemAmountChangeEvent.amount} is a non-final {@code long} with a setter, so the protocol
 * was plainly "a listener writes the change back". <b>No listener ever did.</b> All three read
 * {@code event.getAmount()} — the treat one for {@code Math.abs(...)} — and none assigned it. There is
 * no {@code item.setAmount(...)} anywhere on this path: {@code BeeService.feed} does not consume the
 * treat either (it logs, rolls the gift, and adds bond), and {@code EggManager.hatch} never touches
 * the egg. So in the monolith an egg or a treat fed through a hive slot was <b>used and not spent</b>.
 *
 * <p><b>It is reproduced here rather than fixed.</b> Consuming the item is not additive: eggs and
 * treats are the inputs to the core loop, so making them finite changes the economy, and the only
 * evidence available says the monolith did not do it. {@link HiveSlotWiringTest
 * .anEggUsedInASlotIsNotConsumedWhichIsTheMonolithsOwnBehaviour} pins the non-consumption so it
 * cannot change by accident in either direction.
 *
 * <p>The fix, when the owner wants it, is one call in {@link #use} — {@link #charge} below, which
 * already exists and is used by {@link UseJellyListener} for the jellies the monolith <em>did</em>
 * charge for. That asymmetry is not an oversight either: {@code UseJellyPayloadListener} really did
 * end with {@code playerService.addItem(gamePlayer, item, -usedAmount)}.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It writes a player's roster, reads their inventory and sends them a packet, from inside a
 * {@code PayloadListener} body. Nothing here may be reached from the injected {@code executor}, which
 * {@code AGENTS.md} reserves for I/O and database writes.
 */
@Slf4j
public class HiveSlotItemUseListener implements PayloadListener<HiveSlotItemUsePayload> {

    private final BssEggHatchService hatchService;
    private final BssTreatFeedService treatFeedService;
    private final HiveSlotMenu menu;

    public HiveSlotItemUseListener(BssEggHatchService hatchService,
                                   BssTreatFeedService treatFeedService,
                                   HiveSlotMenu menu) {
        this.hatchService = hatchService;
        this.treatFeedService = treatFeedService;
        this.menu = menu;
    }

    @Override
    public String getChannel() {
        return BssChannel.HIVE_SLOT_ITEM_USE;
    }

    @Override
    public Class<? extends dev.matswuuu.message.deserializer.MessageDeserializer>
    getDeserializerClass() {
        // The monolith's message was the framework's own type and named no deserializer; the frozen
        // channel was nonetheless handled by the JSON path, and JsonMessageDeserializer is what every
        // payload listener in this repository uses. Naming it is the explicit form of the default.
        return JsonMessageDeserializer.class;
    }

    @Override
    public void onMessage(Player bukkitPlayer, HiveSlotItemUsePayload payload) {
        BeeSwarmPlayer player = HiveSlotMenu.playerOf(bukkitPlayer);
        if (player == null) {
            log.warn("Refused a hive slot item use for '{}': they are not a Beeswarm player.",
                    bukkitPlayer.getName());
            return;
        }

        GameObject item = player.getInventory().getItem(payload.itemName()).orElse(null);
        if (item == null) {
            log.warn("Refused a hive slot item use for {}: they hold no item named '{}'.",
                    player.getId(), payload.itemName());
            return;
        }
        // The monolith's own guard, verbatim, and in the same place: `if (item.getAmount() < amount)`
        // logged "Player {} doesn't have {}:{}. Probably cheater" and returned.
        long held = quantityOf(item);
        if (held < payload.amount()) {
            log.warn("Player {} doesn't have {}:{}. Probably cheater", player.getId(),
                    payload.itemName(), payload.amount());
            return;
        }

        use(player, payload, item);
        // The monolith's last line, and the reason this class is a collaborator rather than a
        // self-contained mechanic: the client redraws the slot from what the use did.
        this.menu.open(player, payload.beeIndex());
    }

    /**
     * The monolith's three listeners, dispatched by item type.
     *
     * <p>Only the two branches that had a listener exist. {@code BssEggHatchService} returns
     * {@link java.util.Optional} and {@link BssTreatFeedService#feed} does too, and <b>empty means the
     * caller must not consume the item</b> — which is why this method consumes nothing at all, not
     * even on success. See the class comment for why that is the monolith's behaviour and not an
     * oversight.
     */
    private void use(BeeSwarmPlayer player, HiveSlotItemUsePayload payload, GameObject item) {
        if (item instanceof BssEgg egg) {
            this.hatchService.hatch(egg, player, payload.beeIndex());
            return;
        }
        if (item instanceof BssTreat treat) {
            this.treatFeedService.feed(treat, player, payload.beeIndex(), Math.abs(payload.amount()));
            return;
        }
        if (item instanceof BssJelly) {
            log.warn("Refused a jelly use on {} for {}: a jelly is rerolled through its own modal, on "
                            + "{}, not by putting it in a slot. The monolith behaved the same way - its "
                            + "slot-item-use event had three listeners and none was for Jelly.",
                    BssChannel.HIVE_SLOT_ITEM_USE, player.getId(), BssChannel.HIVE_SLOT_USE_JELLY);
            return;
        }
        // Unreachable through the client, which only ever offers the three classes above. Named rather
        // than ignored, because an item family that grows a hive-slot use must add a branch here and
        // this line is what says so.
        log.warn("Refused a hive slot item use for {}: '{}' is a {}, and no hive slot accepts one.",
                player.getId(), payload.itemName(), item.getClass().getSimpleName());
    }

    /**
     * A {@link CountableItem}'s stack size, or {@code 1} for anything else.
     *
     * <p>The monolith's {@code AbstractItem.getAmount()} was on its own base class, so every item had
     * one. Here {@link CountableItem} is the platform's opt-in and an egg deliberately does not
     * implement it — an egg is a singleton per name, like a tool. So an egg answers {@code 1}, which
     * is what the monolith's {@code ItemModifier} hardcoded for the same reason, and the guard above
     * then refuses any egg use asking for more than one.
     */
    private static long quantityOf(GameObject item) {
        return item instanceof CountableItem countable
                ? countable.getQuantity().toLong()
                : 1L;
    }

    /**
     * Subtracts {@code amount} from a stack, or removes the stack if that is all of it.
     *
     * <p><b>The platform's own protocol, transcribed.</b> {@code UseItemHandler.takeItem}, resolved
     * against the {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar with {@code javap}, reads:
     *
     * <pre>{@code
     *   if (amount.lessThanOrEqual(BigNumber.ZERO)) return;
     *   if (item instanceof CountableItem countable) {
     *       if (amount.greaterThanOrEqual(countable.getQuantity())) playerService.takeItem(player, item);
     *       else countable.setQuantity(countable.getQuantity().subtract(amount));
     *   } else {
     *       playerService.takeItem(player, item);
     *   }
     * }</pre>
     *
     * <p>So the test is {@code amount >= quantity} — <b>the charge against the stack, not the stack
     * against the charge</b>. That direction is the whole correctness of the method and the first
     * version of this file had it the other way round, which made spending one jelly out of nine
     * remove all nine: {@code 9 >= 1} reads true, so the "take the whole stack" branch ran on a
     * partial spend. {@link HiveSlotItemUseListenerTest#aJellyChargesOnlyWhatItUsed} is the test that
     * pins the direction.
     *
     * <p>It is transcribed rather than called because {@code takeItem} is {@code protected} on a class
     * this project does not extend, and because it has to be said out loud: <b>{@code
     * SimulatorPlayerService.takeItem} removes the whole stack and does no arithmetic</b> — the
     * inventory's own {@code removeItem} is a {@code Multimap.remove} and never looks at a quantity.
     * That is worth a named helper rather than a bare call at each site.
     *
     * <p>{@code int}, not {@code long}, because {@link dev.matswuuu.simulator.number.BigNumber} has
     * no integral factory — {@code new BigNumber(double)} is the only one — and every {@code int} is
     * exactly representable as a {@code double}. The sole caller's argument is a jellies-charged
     * count that {@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService} bounds by
     * the payload's own {@code int amount}, so the subtraction is exact rather than nearly exact.
     *
     * <p>One caller today, {@link UseJellyListener}. The egg and treat branches above deliberately do
     * not call it; see the class comment.
     */
    static void charge(SimulatorPlayerService<BeeSwarmPlayer> playerService, BeeSwarmPlayer player,
                       GameObject item, int amount) {
        if (amount <= 0) {
            return;
        }
        if (item instanceof CountableItem countable) {
            if (amount >= countable.getQuantity().toLong()) {
                playerService.takeItem(player, item);
            } else {
                countable.setQuantity(countable.getQuantity().subtract((double) amount));
            }
            return;
        }
        playerService.takeItem(player, item);
    }

}
