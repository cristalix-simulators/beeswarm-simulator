package dev.matswuuu.simulator.beeswarm.structure.antaccessor;

import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService;
import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureService;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * The monolith's {@code dev.matswuuu.beeswarm.structure.antaccessor.UserPressAntAccessorListener},
 * whole — because the whole thing was four statements:
 *
 * <pre>{@code
 *     var user = event.getGamePlayer();
 *     if (!user.getItems().containsKey(ItemName.ANT_PASS)) {
 *         MessageUtil.sendMessage(user, I18N.BEESWARM_CHALLENGE_ANT_NOT_ENOUGH_PASSES);
 *         event.setCancelled(true);
 *         return;
 *     }
 *     playerService.addItem(user, ItemName.ANT_PASS, -1);
 *     Wada.get().getCountingManager().show(Counting.builder().messages("§e3", "§62", "§c1", "§cSTART!").build(), user.getPlayer());
 *     antChallengeService.startChallenge(user);
 * }</pre>
 *
 * <h2>The door {@code AntChallengeService} was refused for, and it is one line of wiring</h2>
 *
 * <p>Slice 56 ported the challenge and recorded two named causes for {@code startChallenge} having no
 * production caller: the {@code ant-pass} item, which was a monolith {@code item.base.other} inventory
 * entry and not a {@code GameObject} in this build, and the rule. <b>Both are closed here.</b> The item
 * is {@link dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem}, declared by
 * {@code configs/otherItem.yml} on the prefix the migration tool derives from {@code item.base.other},
 * and this class is the registered rule. The same item also closed the dispenser's
 * {@code Outcome.NO_REWARD} and moved one row of {@code BssShopTest}'s monolith fixture from
 * {@code NOT_REGISTERED} to {@code ITEM_PRICE}.
 *
 * <p>So this is <b>not</b> a service with no reader. {@link AntChallengeService} had three readers and
 * a live once-a-second sweep before this line existed; what it lacked was a way in.
 *
 * <h2>Why there is no cast, unlike the booster's and the dispenser's rules</h2>
 *
 * <p>{@link StructureService} dispatches on {@code getType()}, and {@code ANT_ACCESSOR} is one of the
 * four kinds that are plain {@link Structure} instances with no per-kind state — see
 * {@link dev.matswuuu.simulator.beeswarm.structure.StructureType}'s class comment. The rule reads
 * nothing a subclass would carry, so there is nothing to narrow and no way for a wrong type to arrive.
 *
 * <h2>The stack arithmetic is the platform's, and it is the monolith's too</h2>
 *
 * <p>The monolith's spend was {@code addItem(user, ANT_PASS, -1)} over a {@code Map<String, Long>},
 * whose body is:
 *
 * <pre>{@code
 *     var itemAmount = item.getAmount() + amount;
 *     item.setAmount(itemAmount);
 *     if (itemAmount <= 0) items.remove(itemName); else items.put(itemName, item);
 * }</pre>
 *
 * <p>— so <b>the key is removed at zero</b>, which is what makes the {@code containsKey} gate above it
 * correct for a player on their last pass rather than an infinite press. The platform's
 * {@code SimulatorPlayerService.takeItem} removes the <em>whole entry</em>
 * ({@code getInventory().removeItem(object)}, javap on the resolved jar), so the arithmetic cannot be
 * delegated for a partial spend. This method therefore reproduces the branch the platform's own
 * {@code UseItemHandler.takeItem} makes — {@code if (quantity >= countable.getQuantity()) takeItem(…)
 * else countable.setQuantity(countable.getQuantity().subtract(quantity))} — and
 * {@link dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem}'s javadoc names that method as the
 * reader that makes {@link CountableItem} load-bearing here.
 *
 * <p><b>Reading the item is a name lookup with no type check</b>, and that is safe for one reason worth
 * writing down: {@code SimulatorPlayerInventory.getItem(String)} filters on
 * {@code GameObject.getName().equals(name)} and maps with an identity lambda
 * ({@code lambda$getItem$0} / {@code lambda$getItem$3}, javap), so the target type is unchecked. It
 * cannot answer the wrong class here because {@code GameObjectService.cacheConfig} rejects a duplicate
 * definition name across <em>every</em> registered {@code GameObjectConfig} — so the only object in the
 * inventory whose name is {@code ant-pass} is a {@link BssOtherItem}. This is the same shape
 * {@code BeeSwarmPlayerInventory.getTool}'s {@code getItem(name).map(BssItem.class::cast)} relies on.
 *
 * <h2>The refusal, and why it is a new {@code Outcome}</h2>
 *
 * <p>The monolith cancelled the event and sent {@code beeswarm.challenge.ant.not-enough-passes}
 * ({@code "§cНет пропуска!"}). This project has no i18n layer, so the line is
 * {@link #NO_PASS_MESSAGE} — a hardcoded literal in English — delivered through a
 * {@link BiConsumer} seam, which is {@code SproutService}'s and {@code PhenomenonService}'s shape and
 * reuses {@code BeeSwarmSimulatorModule}'s existing {@code notifySproutPlayer}. The English rather
 * than the Russian is the same decision those two services made and for the same reason:
 * {@code AGENTS.md} says user-facing strings are hardcoded literals, and the port's convention has
 * been English for every <em>new</em> string.
 *
 * <p>It answers {@link StructureService.Outcome#NO_ITEM}, which this slice added. None of the five
 * existing values is true of "the player has not got the pass this costs": {@code RULE_NOT_PORTED} says
 * nothing here knows how to do this, {@code NO_REWARD} says the rule ran and had <em>nothing to give
 * it</em> — the opposite direction — and {@code NO_FIELD} is the booster's colour gate. That is the
 * same distinction {@code NO_REWARD} was added for, and it costs the cooldown either way, because
 * {@code StructureService.press} charges it for every outcome but {@code ACTIVATED} and the monolith's
 * MONITOR handler charged it for a cancelled event too.
 *
 * <h2>What is NOT ported, and it is one line</h2>
 *
 * <p>The Wada {@code Counting} overlay — {@code messages("§e3", "§62", "§c1", "§cSTART!")}. It is a
 * client-side countdown shown through {@code Wada.get().getCountingManager()}, and this platform has no
 * counting manager at all: {@code unzip -l} over the resolved {@code dev.matswuuu.simulator:plugin}
 * jar matches nothing for {@code count} except {@code DonateCustomizer}, and the {@code mod} module is a
 * twelve-line entrypoint that sends nothing. {@link AntChallengeService#startChallenge} already sends
 * {@code BssChannel.ANT_CHALLENGE_START} carrying the duration, which is the nearest thing this build
 * has and is the client half's to interpret — but claiming it <em>replaces</em> the overlay would be a
 * claim about a client that does not exist here. Excluded and named rather than invented.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It writes a player's inventory and starts a challenge, which teleports. The sole production caller
 * is {@link dev.matswuuu.simulator.beeswarm.structure.StructureNpcPlacer}'s NPC right-click callback,
 * which is a Bukkit packet handler. Never from the injected {@code executor}, which {@code AGENTS.md}
 * reserves for I/O and database writes.
 */
@Slf4j
public class AntAccessorStructureService implements StructureService.StructureRule {

    /**
     * The one pass this rule spends, and the name {@code GameObjectService} keys its definition under.
     *
     * <p>The monolith's {@code ItemName.ANT_PASS}, verbatim. It is public because it is the string a
     * config, a test and a log line all have to name, and a constant in three packages is how a rename
     * becomes a silent miss.
     */
    public static final String ANT_PASS = "ant-pass";

    /**
     * The one refusal line, and the monolith's string in English.
     *
     * <p>The monolith sent {@code I18N.BEESWARM_CHALLENGE_ANT_NOT_ENOUGH_PASSES} =
     * {@code "beeswarm.challenge.ant.not-enough-passes"}, whose only entry at e08774ee is
     * {@code localization/challenge/ant/en_US.json} → {@code "§cНет пропуска!"}. This project has no
     * i18n layer, so the key has no resolver and the Russian would be a literal on a server that may
     * not be one. The English is the same decision
     * {@link dev.matswuuu.simulator.beeswarm.field.sprout.SproutService} and
     * {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService} made, and the {@code §c} is
     * the monolith's own colour prefix carried through verbatim — it is a formatting code rather than
     * prose.
     *
     * <p>Public because it is a user-facing string a test should be able to read rather than match by
     * a shape, and because a text pass that owns these will look for a constant rather than a literal
     * buried in a {@code log.debug}.
     */
    public static final String NO_PASS_MESSAGE = "§cNo ant pass!";

    private final AntChallengeService antChallengeService;
    private final SimulatorPlayerService<BeeSwarmPlayer> playerService;
    private final BiConsumer<BeeSwarmPlayer, String> message;

    /**
     * @param antChallengeService the challenge this rule starts. Taken as the service rather than as a
     *                            {@code BiConsumer} so the wiring test can assert it is the field and
     *                            not a lambda, which is the same reason {@code SproutSummonerStructureService}
     *                            takes the service
     * @param playerService      the platform's, for <b>one</b> thing: removing a whole entry when the
     *                            player was down to their last pass. A partial spend is arithmetic on the
     *                            object itself, because {@code takeItem} has no quantity argument —
     *                            see the class comment
     * @param message            the composition root's chat-line seam, for the one refusal the monolith
     *                            told the player about. A {@link BiConsumer} rather than a
     *                            {@link java.util.function.Consumer} so it is
     *                            {@code BeeSwarmSimulatorModule#notifySproutPlayer} unchanged — that
     *                            method is already {@code Player#sendMessage(String)} with the
     *                            logged-out race handled, and {@code SproutService} and
     *                            {@code PhenomenonService} take the same two-argument shape
     */
    public AntAccessorStructureService(AntChallengeService antChallengeService,
                                       SimulatorPlayerService<BeeSwarmPlayer> playerService,
                                       BiConsumer<BeeSwarmPlayer, String> message) {
        this.antChallengeService = Objects.requireNonNull(antChallengeService, "antChallengeService");
        this.playerService = Objects.requireNonNull(playerService, "playerService");
        this.message = Objects.requireNonNull(message, "message");
    }

    @Override
    public StructureService.Outcome apply(BeeSwarmPlayer player, Structure structure) {
        Optional<BssOtherItem> held = player.getInventory().getItem(ANT_PASS);
        if (held.isEmpty()) {
            // The monolith's `!user.getItems().containsKey(ItemName.ANT_PASS)`, and it is a
            // `containsKey` rather than a quantity test because the key is REMOVED at zero - see the
            // class comment on the stack arithmetic. A stored zero would answer present here and let a
            // player press forever for nothing.
            this.message.accept(player, NO_PASS_MESSAGE);
            log.debug("Player {} pressed {} with no {} in their inventory, so no challenge started and "
                    + "the pass was not spent.", player.getId(), structure, ANT_PASS);
            return StructureService.Outcome.NO_ITEM;
        }

        spend(player, held.orElseThrow());
        this.antChallengeService.startChallenge(player);
        return StructureService.Outcome.ACTIVATED;
    }

    /**
     * Takes one {@code ant-pass} out of the stack, the monolith's {@code addItem(user, ANT_PASS, -1)}.
     *
     * <p>The {@code <= 1} half goes through {@link SimulatorPlayerService#takeItem} and the rest is a
     * subtraction on the object, which is the only order the platform's two APIs allow: {@code takeItem}
     * removes the whole entry (verified by {@code javap} — its entire body is
     * {@code getInventory().removeItem(item)}), so calling it unconditionally would refund nothing and
     * destroy the rest of the stack.
     *
     * <p>Compare {@code compareTo} rather than {@code toInt()}: {@code BigNumber} is a normalised
     * {@code mantissa x 10^exponent} pair and {@code toInt()} truncates, which slice 53 recorded as a
     * real platform hazard for exactly this kind of narrowing. A quantity of {@code 1.0} answers
     * {@code 0} through {@code toInt()} only if it were fractional, so both forms agree here today — and
     * {@code compareTo} is the one that cannot stop agreeing later. The operand is a
     * {@link BssOtherItem#one()} rather than {@code BigNumber.ONE} for the reason that method exists at
     * all: {@code BigNumber}'s arithmetic mutates its receiver, and a shared constant in a subtraction
     * is one refactor away from a JVM-wide corruption.
     */
    private void spend(BeeSwarmPlayer player, BssOtherItem pass) {
        BigNumber quantity = pass.getQuantity();
        if (quantity.compareTo(BssOtherItem.one()) <= 0) {
            this.playerService.takeItem(player, pass);
            return;
        }
        pass.setQuantity(quantity.subtract(BssOtherItem.one()));
    }

}
