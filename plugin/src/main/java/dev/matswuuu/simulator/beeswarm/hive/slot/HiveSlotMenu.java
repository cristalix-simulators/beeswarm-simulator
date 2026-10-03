package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEgg;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.GameObject;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * The hive slot's view: which bee sits in slot {@code n}, and which items may be put into it. The
 * monolith's {@code dev.matswuuu.beeswarm.hive.slot.HiveSlotMenu}.
 *
 * <h2>It is also the refresh step, and that is why two listeners call it</h2>
 *
 * <p>The monolith called {@code open} from three places: the right-click listener, the end of
 * {@code GamePlayerHiveSlotItemUseMessageListener}, and the end of {@code UseJellyPayloadListener}.
 * Only the last two are ported, and for the same reason — both are "do the thing, then tell the
 * client what the slot looks like now". The refresh is not decoration: without it a client that
 * fed a treat would still draw the bond it had before.
 *
 * <h2>What is <b>not</b> here, and each exclusion is a reason</h2>
 *
 * <ul>
 *   <li><b>The {@code BeeSwarmGamePlayerService} recipient.</b> The monolith sent through
 *       {@code messageService.send(gamePlayer, ...)} where {@code gamePlayer} was its own {@code User}.
 *       Here the platform's {@link MessageService} takes a Bukkit {@code Player}, which
 *       {@link BeeSwarmPlayer#getPlayer()} supplies.</li>
 *   <li><b>The four-class filter is a three-class filter.</b> The monolith's {@code ITEM_CLASSES} was
 *       {@code {Egg, CertainEgg, Jelly, Treat}} and its {@code EMPTY_ITEM_CLASSES} was
 *       {@code {Egg, CertainEgg}}. {@link BssEgg} carries a {@link dev.matswuuu.simulator.beeswarm.item.egg.BssEggKind}
 *       that is {@code RANDOM} or {@code CERTAIN}, so one platform class is the monolith's two — the
 *       <em>egg vs certain egg</em> split is a config distinction here, not a type distinction.</li>
 *   <li><b>The client listener,</b> the menu element and the modals. {@code mod} is a twelve-line
 *       entrypoint. See {@link HiveSlotMenuOpenPayload}.</li>
 * </ul>
 *
 * <h2>The sort is the monolith's, and it is only a display order</h2>
 *
 * <p>{@code playerItems.sort(Comparator.comparing(o -> o.getClass().getName()))} then filter. The
 * filter preserves the sort's order, so sorting the three candidate lists together and filtering
 * after is the same sequence the monolith produced — and it is a display order with no reader but a
 * client. It is <b>not</b> the hive slot order: that is {@code WorldHiveSlots}' y-sort, over bee
 * indices, and the two have nothing to do with each other.
 *
 * <h2>An out-of-range index is refused, where the monolith threw</h2>
 *
 * <p>{@code gamePlayer.getBees().get(beeIndex)} threw {@link IndexOutOfBoundsException} on a stale
 * index, out of a per-press main-thread path. Every other refusal in this repository logs and
 * declines; this one does the same, and the two callers that can produce a stale index
 * ({@link HiveSlotItemUseListener}, {@link UseJellyListener}) have already refused by the time they
 * get here — so this is a backstop, not the usual answer.
 *
 * <p><b>Threading: main thread</b>, because it reads a Bukkit {@code Player} to send through. Every
 * caller is a {@code PayloadListener} body.
 */
@Slf4j
public class HiveSlotMenu {

    /** The items a slot with no bee accepts: the monolith's {@code EMPTY_ITEM_CLASSES}. */
    private static final Set<Class<?>> EMPTY_ITEM_CLASSES = Set.of(BssEgg.class);

    /** The items an occupied slot accepts: the monolith's {@code ITEM_CLASSES}, minus the merge. */
    private static final Set<Class<?>> ITEM_CLASSES = Set.of(BssEgg.class, BssJelly.class, BssTreat.class);

    private final MessageService messageService;
    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;

    /**
     * @param beeTypes the catalogue a slot's species resolves against. A <b>supplier</b> rather than a
     *                 bound bean, for {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts}'s
     *                 reason: {@code ConfigurationService} rebinds a prefix into a fresh instance on
     *                 every {@code reload()}, so a captured bean would freeze the species a menu draws
     *                 at boot and a {@code /sim reload} that re-coloured one would not be visible.
     *                 {@code ConfigSupplier} has two abstract methods and so is not a functional
     *                 interface — {@code configModule.getBeeTypeConfig()} is a real one, which is why
     *                 this takes the type rather than a {@code Function}
     */
    public HiveSlotMenu(MessageService messageService, ConfigSupplier<BssBeeTypeConfig> beeTypes) {
        this.messageService = Objects.requireNonNull(messageService, "messageService");
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
    }

    /**
     * Sends the slot's view. The monolith's {@code open}, with the same four reads in the same order.
     *
     * @param beeIndex the hive slot, which is the roster index — the same integer the bee chain's
     *                 {@code handle(playerId, index, bee)} is handed, and therefore the same integer
     *                 {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts} is asked about
     */
    public void open(BeeSwarmPlayer player, int beeIndex) {
        if (beeIndex < 0 || beeIndex >= player.getBees().size()) {
            log.warn("Refused to draw hive slot {} for {}: their roster holds {}. A stale index from "
                            + "a client, or a menu for a slot their roster does not have.",
                    beeIndex, player.getId(), player.getBees().size());
            return;
        }
        BeeSwarmPlayer.BeeEntry entry = player.getBees().get(beeIndex);
        boolean occupied = entry != null;

        HiveSlotBeeData beeData = HiveSlotBeeData.of(entry);
        HiveSlotBeeTypeData beeTypeData = null;
        if (occupied) {
            // The monolith's requireByName-equivalent was `beeType.getName()` off the bee itself. Here
            // the entry carries only a name, and a species configs/bee.yml no longer declares must
            // not take a per-press path down - the same "refuse and say why" shape
            // BssEggHatchService uses for a certain egg naming a type the catalogue has lost.
            var beeType = this.beeTypes.get().getBeeTypesByName().get(entry.getType());
            if (beeType == null) {
                log.warn("Cannot draw hive slot {} for {}: simulator.beeswarm.bee declares no bee "
                                + "type named '{}'. The slot is sent without its species rather than "
                                + "not at all.",
                        beeIndex, player.getId(), entry.getType());
            } else {
                beeTypeData = HiveSlotBeeTypeData.of(beeType);
            }
        }

        Set<Class<?>> allowed = occupied ? ITEM_CLASSES : EMPTY_ITEM_CLASSES;
        var payload = new HiveSlotMenuOpenPayload(beeIndex, beeData, beeTypeData,
                offeredItems(player, allowed));

        org.bukkit.entity.Player bukkit = player.getPlayer();
        if (bukkit == null) {
            log.warn("Refused to send the hive slot {} view to {}: they have no Bukkit player, so "
                    + "there is nobody to send it to.", beeIndex, player.getId());
            return;
        }
        this.messageService.send(bukkit, BssChannel.HIVE_SLOT_MENU_OPEN, payload);
    }

    /**
     * The player's items of an allowed class, ordered by class name.
     *
     * <p>The monolith sorted every item the player held and then filtered, which is the same sequence
     * as gathering the three candidate classes and sorting them together — a filter preserves the
     * order it filters.
     */
    private static List<GameObject> offeredItems(BeeSwarmPlayer player, Set<Class<?>> allowed) {
        List<GameObject> candidates = new ArrayList<>();
        candidates.addAll(player.getInventory().getItems(BssEgg.class));
        candidates.addAll(player.getInventory().getItems(BssJelly.class));
        candidates.addAll(player.getInventory().getItems(BssTreat.class));
        candidates.sort(Comparator.comparing(item -> item.getClass().getName()));

        List<GameObject> offered = new ArrayList<>(candidates.size());
        for (GameObject item : candidates) {
            if (allowed.stream().noneMatch(type -> type.isAssignableFrom(item.getClass()))) {
                continue;
            }
            offered.add(item);
        }
        return offered;
    }

    /**
     * The player a Bukkit entity is, or {@code null}.
     *
     * <p>{@code Player#getBungeePlayer()} rather than {@code Bukkit.getPlayer(name)}: the platform's
     * own {@code UseItemHandler} resolves a payload's player exactly this way, so a hive slot
     * listener and a booster use go through one door. Every caller already holds the
     * {@link BeeSwarmPlayer}, so this exists for the one place that starts from a Bukkit entity —
     * the payload listeners — and is not a second route to the same answer anywhere else.
     *
     * <p>{@code null} is a real answer — the payload arrived for a player who has since left — and is
     * the logged-out race {@code ServerBeeHiveHandler.makeHoney} already drops rather than throws on.
     */
    static BeeSwarmPlayer playerOf(org.bukkit.entity.Player bukkitPlayer) {
        return bukkitPlayer.getBungeePlayer() instanceof BeeSwarmPlayer player ? player : null;
    }

}
