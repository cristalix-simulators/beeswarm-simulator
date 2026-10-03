package dev.matswuuu.simulator.beeswarm.item.jelly;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.BssEggHatchService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Random;

/**
 * Applies a jelly: rolls a rarity off the jelly's own ladder, then replaces the bee with a random bee
 * of that rarity, <b>keeping the bond the old one had</b>.
 *
 * <p>The monolith's {@code dev.matswuuu.beeswarm.item.jelly.JellyManager}, 151 LOC, of which this is
 * the roll and the call. What is ported, and what is not, is worth stating as a list rather than
 * leaving a reader to diff two files.
 *
 * <h2>What is genuinely portable, and it is the whole mechanic</h2>
 *
 * <ol>
 *   <li><b>The data</b> — {@link BssJelly#getGiftedChance()}, {@link BssJelly#getChances()},
 *       {@link BssJelly#getAvailableRarities()}, all verbatim from {@code jelly.yml}.</li>
 *   <li><b>{@code getGuaranteedRequired}</b> — {@code (int)(1 / probability)}. RARE costs one jelly,
 *       EPIC 649 and LEGENDARY 5000 for royal-jelly; that is how many jellies buy a rarity
 *       <em>for certain</em>.</li>
 *   <li><b>The guaranteed step</b> — the rarest rung whose price the player's amount covers, found by
 *       walking the ladder from the most expensive rung down and keeping the last one still
 *       affordable.</li>
 *   <li><b>The extra-unit walk</b> — each additional jelly either keeps the current rarity or steps one
 *       rung <b>rarer</b> with that rung's chance, and stops early when the requested floor is met. The
 *       direction is the one thing about a jelly that is easy to get exactly backwards:
 *       {@code getNext} is {@code lowerKey} on a ladder ordered by the chance <em>value</em>, and the
 *       next-smaller chance is the <em>rarer</em> rarity. RARE is the cheapest rung at one jelly and
 *       MYTHIC the dearest at fifty million, so the surplus climbs — see {@link BssJelly} for the
 *       whole derivation.</li>
 *   <li><b>The placement</b>, delegated to {@link BssEggHatchService#transform} — which is where the
 *       monolith put it too, since {@code JellyManager} called {@code EggManager.transform}. "Replace
 *       in place, carry the bond, and hand back a {@code certain-egg-<name>} if the one destroyed was
 *       EVENT or SECRET" is one rule and there is now one implementation of it.</li>
 * </ol>
 *
 * <h2>What is not, and each exclusion is a reason rather than an omission</h2>
 *
 * <ul>
 *   <li><b>Every appearance of {@code gifted}.</b> The monolith rolled {@code getGiftedProbability}
 *       twice — once before the extra-unit loop and once inside it — and handed the result to
 *       {@code EggManager.transform}, which called {@code BeeService.giftBee} to set a
 *       {@code boolean} and merge the bee type's {@code giftedBonus} stat map in or out.
 *       {@link BeeSwarmPlayer.BeeEntry} is a frozen document element holding {@code type},
 *       {@code level} and {@code bond}: there is nowhere for the flag to live, and
 *       {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee#isGifted()} is a constant {@code false}
 *       for that reason. {@link BssJelly#getGiftedChance()} is carried so the gifting wave finds it —
 *       {@code star-jelly} is {@code 1}, which would gift every bee it touched.</li>
 *   <li><b>{@code JellyUsageSettings.requireGifted}</b> — "keep rolling until it is gifted" — is the
 *       same exclusion and is not ported as a parameter, because it can never be satisfied: the
 *       request would always exhaust the stack and transform to ungifted. A permanently-refusing
 *       option is a lie the compiler cannot catch.</li>
 *   <li><b>{@code JellyUsageSettings.requiredRarity} IS ported</b>, as
 *       {@link #transform}'s {@code minimumRarity}: it is decidable, it is the other half of the same
 *       modal, and dropping it would throw away a working mechanic. The modal itself is Wave 3 — the
 *       payload is {@code bss:use-jelly}, the frozen {@code BssChannel.HIVE_SLOT_USE_JELLY}, and the
 *       {@code mod} module is a twelve-line stub — so it arrives as a method argument here and as a
 *       payload field then.</li>
 *   <li><b>{@code getDiscoveredBees} and {@code addDiscoveredBee}</b> — a map of up to {@code amount}
 *       randomly chosen bee names at or below the rolled rarity, marked undiscovered, with the
 *       transformed one marked found. There is no discovery set on this platform; it is what
 *       {@code DiscoverBeeTypeQuestRequirementProvider} reads and quests are {@code deferred | later}
 *       with {@code quest/} frozen.</li>
 *   <li><b>Both quest calls</b> — {@code questService.updateProgress(DISCOVER_BEE_TYPE)} and the
 *       {@code UserCompleteTaskEvent(FEED_TREAT_TO_BEE, jelly.getName(), amount)}. Same reason.</li>
 *   <li><b>{@code MessageUtil.sendMessage}</b>, twice. No i18n layer.</li>
 * </ol>
 *
 * <p><b>And this class had no caller in production until the hive-slot slice</b>, for the same reason
 * {@link BssEggHatchService} had none: in the monolith an item was used by putting it in a hive slot,
 * which fired a client payload. The slice that wrote this comment added no channel, so the service was
 * constructed in {@code registerBeans()} as a statement with no assignment and its behaviour was
 * driven from tests.
 *
 * <p><b>That is no longer true, and the difference from the egg is worth stating.</b> The egg's caller
 * arrived on {@code bss:slot_item_use}, the monolith's general "put an item in a slot" channel — where
 * a jelly did nothing, because that event had three listeners and none was for {@code Jelly}. This
 * service's caller arrived on {@link dev.matswuuu.simulator.beeswarm.hive.slot.UseJellyListener} and
 * {@code bss:use-jelly}, the jelly modal's own channel, which is where the monolith really did reroll:
 * {@code UseJellyPayloadListener} ended with {@code playerService.addItem(gamePlayer, item,
 * -usedAmount)}, so this is the one slot path that spends. It is still <b>not</b> one of the composition
 * root's handed-out services: its reader is {@code UseJellyListener}, built in the same file, so a field
 * would be a second reference to something a caller already holds.
 *
 * <h2>The return value is the number of jellies to charge, and {@code 0} is the refusal</h2>
 *
 * <p>The monolith's {@code transformBee} returned {@code usedAmount} and the caller did
 * {@code playerService.addItem(gamePlayer, item, -usedAmount)} — so a refused transform charged
 * nothing, and a transform that was satisfied before the budget ran out charged only what it used. Both
 * are preserved, and {@link BssJelly} is a {@link dev.matswuuu.simulator.game.CountableItem} so the
 * subtraction is a stack subtraction rather than a removal of the whole entry.
 *
 * <p>It is an {@code int} because that is what the monolith returned and what an inventory stack is
 * counted in here; the loop that produces it is bounded by {@code amount}, so it cannot overflow.
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>It writes a player's roster and rolls a {@link Random}, so it belongs on the main thread like
 * every {@code PayloadListener} body. Nothing here may be reached from the injected {@code executor}.
 */
@Slf4j
public class BssJellyTransformService {

    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;
    private final BssEggHatchService hatchService;
    private final Random random;

    /**
     * @param beeTypes     the catalogue a rolled rarity resolves against, and the one that says which
     *                     species a bee currently is. A SUPPLIER for {@link
     *                     dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts}'s reason: a captured
     *                     bean would freeze the catalogue at boot and a {@code /sim reload} that
     *                     added a species would not be visible
     * @param hatchService the placement. Its {@code transform} is the monolith's
     *                     {@code EggManager.transform(Rarity, User, Bee, boolean)}, which is what
     *                     {@code JellyManager} called — so the give-back and the bond carry-over live
     *                     in one place rather than two
     * @param random       the roll. A constructor argument for {@link BssEggHatchService}'s reason:
     *                     deterministic under test, genuinely random in production
     */
    public BssJellyTransformService(ConfigSupplier<BssBeeTypeConfig> beeTypes,
                                    BssEggHatchService hatchService,
                                    Random random) {
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
        this.hatchService = Objects.requireNonNull(hatchService, "hatchService");
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * The monolith's {@code transformBee(user, bee, jelly, amount, settings)}, with a
     * {@link BssBeeRarity#COMMON} floor — which is what an unset {@code requiredRarity} means, since
     * {@code JellyUsageSettings.test} is {@code bestRarity.ordinal() >= requiredRarity.ordinal()} and
     * nothing is below {@code COMMON}.
     *
     * @return the jellies to charge, or {@code 0} if the transform was refused — in which case the bee
     *         is untouched and the caller must not spend anything
     */
    public int transform(BssJelly jelly, BeeSwarmPlayer player, int beeIndex, int amount) {
        return transform(jelly, player, beeIndex, amount, BssBeeRarity.COMMON);
    }

    /**
     * {@link #transform(BssJelly, BeeSwarmPlayer, int, int)} with the floor the monolith's modal set.
     *
     * <p>The monolith's loop, transcribed:
     *
     * <pre>{@code
     *   var rarities = new ArrayList<>(jelly.getChances().sequencedKeySet());  // ascending by chance
     *   Collections.reverse(rarities);                                        // dearest first
     *   Rarity bestRarity = null;
     *   var gifted = rand <= getGiftedProbability(...);
     *   for (var rarity : rarities) {
     *       var required = getGuaranteedRequired(...);
     *       if (amount >= required) bestRarity = rarity;
     *   }
     *   usedAmount += getGuaranteedRequired(..., bestRarity);
     *   if (!settings.test(bestRarity, gifted)) {
     *       for (var i = usedAmount; i < amount; i++) {
     *           usedAmount++;
     *           gifted = rand <= getGiftedProbability(...);
     *           if (settings.test(bestRarity, gifted)) break;
     *           var nextRarity = getNext(jelly, bestRarity);
     *           if (nextRarity != null && rand < getTransformProbability(..., nextRarity)) {
     *               bestRarity = nextRarity;
     *           }
     *           if (settings.test(bestRarity, gifted)) break;
     *       }
     *   }
     *   eggManager.transform(bestRarity, gamePlayer, bee, gifted);
     * }</pre>
     *
     * <p>Everything above is here except the two {@code gifted} lines, which are the exclusion the
     * class comment names. {@code Collections.reverse} is not needed: the ladder is already a
     * {@code TreeMap}, so iterating it backwards is {@code descendingMap()}, and that is what makes
     * "cheapest first, keep overwriting" a two-line loop rather than a copy-and-reverse.
     *
     * @param minimumRarity the floor the result must reach or better, from the monolith's
     *                      {@code JellyUsageSettings.requiredRarity}; {@link BssBeeRarity#COMMON} for no
     *                      floor, which is the case where the extra-unit loop never runs. It is
     *                      {@code requiredRarity} and not the settings object because the object's other
     *                      half — {@code requireGifted} — can never be satisfied here and is named in
     *                      the class comment
     * @return the jellies to charge, or {@code 0} if refused
     */
    public int transform(BssJelly jelly, BeeSwarmPlayer player, int beeIndex, int amount,
                         BssBeeRarity minimumRarity) {
        if (jelly == null || player == null || amount <= 0) {
            return 0;
        }
        if (jelly.chanceLadder().isEmpty()) {
            // Either nothing has normalised this jelly, or two of its rarities share a chance - see
            // BssJelly#chanceLadder. BssJellyConfig rejects the second at boot by name; this is the
            // runtime half, and it charges nothing either way.
            log.warn("Refused the jelly '{}' for bee {} of {}: it has no usable rarity ladder. An "
                            + "un-normalised jelly has none, and so does one whose chances price two "
                            + "rarities the same.",
                    jelly.getName(), beeIndex, player.getId());
            return 0;
        }
        if (beeIndex < 0 || beeIndex >= player.getBees().size()) {
            log.warn("Refused the jelly '{}' for bee {} of {}: their roster holds {}.",
                    jelly.getName(), beeIndex, player.getId(), player.getBees().size());
            return 0;
        }

        BssBeeRarity held = heldRarity(player.getBees().get(beeIndex));
        if (held == null) {
            return 0;
        }
        if (!jelly.getAvailableRarities().contains(held)) {
            // The monolith's FIRST TWO LINES, and the whole of the availableRarities field:
            //   if (!jelly.getAvailableRarities().contains(bee.getBeeType().getRarity())) return 0;
            //
            // On the BEE's rarity and not on the rolled one, which is a distinction that changes the
            // whole mechanic and that this method got wrong in its first draft: both shipped jellies
            // declare COMMON..MYTHIC, so a gate on the ROLL would pass for every bee in the game and
            // the field would be inert. What it excludes is the bee the player already owns - an EVENT
            // or a SECRET bee - because the transform replaces that bee in place and destroying a
            // certain-egg-only species is not something a reroll may do.
            log.warn("Refused the jelly '{}' for a {} bee of {}: its availableRarities are {}.",
                    jelly.getName(), held, player.getId(), jelly.getAvailableRarities());
            return 0;
        }

        BssBeeRarity current = guaranteedRarity(jelly, amount);
        if (current == null) {
            // Amount below the cheapest rung's price, which is RARE at one jelly and so only reachable
            // at a non-positive amount - which the guard above already refuses. Named rather than
            // assumed, because a null here would otherwise be a NullPointerException inside the roll.
            log.warn("Refused the jelly '{}' for bee {} of {}: {} of them cannot afford even the "
                            + "cheapest rung.", jelly.getName(), beeIndex, player.getId(), amount);
            return 0;
        }

        int used = guaranteed(jelly, current);
        if (used < 0) {
            // Only reachable if the guaranteed rarity is the one the gate just let through and it has
            // no price - impossible, since the loop below only picks a rung it priced. Named anyway,
            // because the alternative is a used count of -1 subtracting from a stack.
            log.warn("Refused the jelly '{}' for bee {} of {}: no price for its guaranteed rarity {}.",
                    jelly.getName(), beeIndex, player.getId(), current);
            return 0;
        }

        BssBeeRarity floor = minimumRarity == null ? BssBeeRarity.COMMON : minimumRarity;
        BssBeeRarity best = current;
        while (used < amount && !reaches(best, floor)) {
            used++;
            Optional<BssBeeRarity> next = jelly.nextRarity(best);
            if (next.isEmpty()) {
                // The dearest rung has nothing rarer beside it, so the walk is over. The monolith's
                // `if (nextRarity != null)` guard, and it is reachable whenever the requested floor
                // is above the best the jelly can roll: the surplus is spent and the rarity does not
                // move, which is what the monolith did too.
                break;
            }
            double chance = jelly.getChances().get(next.get());
            if (this.random.nextDouble() < chance) {
                best = next.get();
            }
        }

        // The bond is read HERE, off the entry the transform is about to replace, and handed over
        // explicitly. This is the monolith's `beeService.increaseBond(newBee, bee.getBond())` and it
        // is the difference between a reroll and a reset: a jelly that dropped the bond would take a
        // level-44 bee back to level 1, which is the opposite of what a player spends fifty million
        // jellies on.
        long carried = player.getBees().get(beeIndex).getBond();
        Optional<BeeSwarmPlayer.BeeEntry> transformed =
                this.hatchService.transform(best, player, beeIndex, carried);
        if (transformed.isEmpty()) {
            return 0;
        }
        log.info("Transformed bee {} of {} from a {} bee into a {} bee using {} of '{}'.",
                beeIndex, player.getId(), current, best, used, jelly.getName());
        return used;
    }

    /**
     * The rarity of the species the bee <em>currently</em> is — the monolith's
     * {@code bee.getBeeType().getRarity()}, and the only thing {@code availableRarities} is a gate on.
     *
     * @return the rarity, or {@code null} when {@code simulator.beeswarm.bee} no longer declares the
     *         species, which is a {@link BssBeeTypeConfig} defect and is the one case that cannot be
     *         answered as "not available"
     */
    private BssBeeRarity heldRarity(BeeSwarmPlayer.BeeEntry entry) {
        BssBeeType beeType = this.beeTypes.get().getBeeTypesByName().get(entry.getType());
        if (beeType == null) {
            log.warn("Refused a jelly for a bee of {}: simulator.beeswarm.bee declares no bee type "
                    + "named '{}'.", entry.getType(), entry.getType());
            return null;
        }
        return beeType.getRarity();
    }

    /**
     * The guaranteed step: the dearest rung whose price {@code amount} covers.
     *
     * <p>Descending the ladder and keeping the last affordable rung is the monolith's
     * {@code Collections.reverse} + {@code if (amount >= required) bestRarity = rarity;}. Descending
     * the ladder is {@code descendingMap()}, so no copy-and-reverse is needed and the order is the
     * <em>price</em> order rather than the enum's — which, for a jelly, is the reverse of it.
     *
     * @return the rarity, or {@code null} if {@code amount} cannot afford even the cheapest rung
     */
    private BssBeeRarity guaranteedRarity(BssJelly jelly, int amount) {
        BssBeeRarity chosen = null;
        for (Map.Entry<Double, BssBeeRarity> rung : jelly.chanceLadder().descendingMap().entrySet()) {
            if (jelly.guaranteedRequired(rung.getValue()).orElse(Long.MAX_VALUE) <= amount) {
                chosen = rung.getValue();
            }
        }
        return chosen;
    }

    /**
     * The number of jellies the guaranteed rung costs, or {@code -1} when it has no price.
     *
     * <p>{@code @NotEmpty} and {@code @Positive} on {@link JellyDefinition}'s map values mean a live
     * jelly's rungs are all priced, so the {@code -1} is defensive rather than reachable — and the
     * caller treats it as a refusal rather than charging a negative.
     */
    private static int guaranteed(BssJelly jelly, BssBeeRarity rarity) {
        OptionalLong price = jelly.guaranteedRequired(rarity);
        if (price.isEmpty()) {
            return -1;
        }
        // Clamped, not cast: a rarity priced at 0.00002 needs 50 000 000 jellies, which fits an int,
        // but the config is free to price one at 1e-20 and the monolith's `(int)` cast would wrap that
        // to a negative count and then subtract from the player's stack.
        return (int) Math.min(price.getAsLong(), Integer.MAX_VALUE);
    }

    /**
     * {@code bestRarity.ordinal() >= requiredRarity.ordinal()} — the monolith's
     * {@code JellyUsageSettings.test}, minus its {@code gifted} half.
     *
     * <p>An ordinal comparison and not {@code Rarity.compareTo}, because the monolith's {@code Rarity}
     * was an enum and this one is too, and {@code ordinal} is what it wrote. The rarity order is a
     * balance ladder in {@link BssBeeRarity} and {@code UNCOMMON} sits between {@code COMMON} and
     * {@code RARE} — so "better than RARE" excludes UNCOMMON, which is what the monolith's own
     * comparison did as well, since its enum had the same constant in the same position.
     */
    private static boolean reaches(BssBeeRarity best, BssBeeRarity floor) {
        return best.ordinal() >= floor.ordinal();
    }

}
