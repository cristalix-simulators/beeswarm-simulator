package dev.matswuuu.simulator.beeswarm.item.egg;

import dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Random;

/**
 * Hatches an egg into a bee, and places it in the player's roster. The monolith's
 * {@code dev.matswuuu.beeswarm.hive.slot.listener.GamePlayerUseEggEventListener} and
 * {@code GamePlayerUseCertainEggEventListener}, plus the two managers they called.
 *
 * <h2>This is the only producer of a bee in this tree, and it is what made the hive live</h2>
 *
 * <p>Before it existed there was no way for {@link BeeSwarmPlayer#getBees()} to be non-empty:
 * {@link dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController#tick} iterates the roster, so a
 * player with no bees had nothing to move, nothing to spin and nothing to pay out. And with the roster
 * empty there was nothing for {@link dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource} to be
 * asked about — the hive path could have been fully implemented and still unreachable. The chain from
 * here to honey is: an egg hatches → a {@code BeeEntry} is in the roster → the tick spins it →
 * {@code ServerBeeHiveHandler.makeHoney} asks {@code BeeTypeAmounts} → {@code PollenConversionService}
 * banks it. Two of those four links did not exist before this slice.
 *
 * <h2>What it does NOT do, and the three places that stops</h2>
 *
 * <p>The monolith's listener did four things after hatching. Three of them are absent here, each for
 * a stated reason, and none of them is the hatch:
 *
 * <ul>
 *   <li><b>{@code ModTransferManager.get().send(HIVE_BEE_CREATE, user, name, index)}.</b> The frozen
 *       {@code BssChannel.HIVE_BEE_CREATE} exists and is named here for the record, but the {@code mod}
 *       module is a twelve-line stub and sends nothing either way, so a packet would go to nobody. It
 *       is the client half and belongs with the rest of Wave 3's payloads.</li>
 *   <li><b>{@code bees.addDiscoveredBee(name, gifted)}</b> — the discovery set
 *       {@code DiscoverBeeTypeQuestRequirementProvider} reads, and {@code QuestService}'s
 *       {@code DISCOVER_BEE_TYPE} progress. Quests are {@code deferred | later} and
 *       {@code quest/} is frozen.</li>
 *   <li><b>{@code questService.updateProgress(...)}</b> and
 *       {@code guideService.completeRequirement(user, "get-first-bee", 1)}.</b> Same reason; the guide
 *       store is a guide-wave change.</li>
 * </ul>
 *
 * <p>And the hatch itself had <b>no caller in production</b> until the hive-slot slice. In the monolith
 * an egg was used by
 * putting it in a hive slot, which fired {@code UserUseSlotItemEvent} on
 * {@code bss:slot_item_use} — a client payload, and the slice that wrote this comment built no UI. So
 * this service was constructed in {@code registerBeans()} as a statement with no assignment, exactly
 * like {@code AbilityService}.
 *
 * <p><b>That is no longer true, and the sentence above is left in the past tense on purpose.</b>
 * {@link dev.matswuuu.simulator.beeswarm.hive.slot.HiveSlotItemUseListener} is now that payload
 * listener and takes this service as a constructor argument, so the hatch has its production caller
 * and {@link HiveSwarmPlayer#getBees()} has a producer the game can reach — before it, the only way
 * to put a bee in a roster was a test seeding it by hand. The service is still <b>not</b> one of the
 * composition root's handed-out services and is still built as a local rather than a field: its reader
 * is {@code HiveSlotItemUseListener}, which the composition root builds, so a field here would be a
 * second reference to something a caller in the same file already holds.
 *
 * <h2>It returns {@code Optional}, and that is a contract about the egg not the bee</h2>
 *
 * <p>Empty means <b>refused, and the caller must not consume the egg</b> — the monolith's
 * {@code amount = 0}, which made {@code UseItemHandler.takeItem} return early. Three things refuse:
 * an egg with no {@link BssEggKind} (never normalised, or a definition since removed), a
 * {@link BssEggKind#RANDOM} egg whose rarity matches no bee type, and a {@link BssEggKind#CERTAIN} egg
 * naming a type that {@code configs/bee.yml} no longer declares. All three are config defects, so all
 * three log at {@code warn} naming the egg.
 *
 * <p>They do not throw. That is {@code PollenConversionService.stopConverting}'s reasoning applied
 * forward: this runs from an item use, which is main-thread and per-press, but the wave that calls it
 * may end up on a path where a throw costs more than the log. And a refusal is not a crash either way —
 * nothing happened, so the egg stays in the inventory.
 */
@Slf4j
public class BssEggHatchService {

    /**
     * Rarities whose bees a transform has to give back as an egg, from the monolith's
     * {@code BeeService.createBee}: {@code if (oldRarity == Rarity.EVENT || oldRarity ==
     * Rarity.SECRET)}.
     *
     * <p>Why: {@code certain-egg-<name>} is the only way to obtain one, so overwriting a {@code EVENT}
     * or {@code SECRET} bee with a random egg would destroy something the player paid a
     * {@code certain-egg-*} for and could not get back. The monolith gave the egg back automatically
     * and it is given back here.
     */
    private static final List<BssBeeRarity> RETURNABLE_RARITIES =
            List.of(BssBeeRarity.EVENT, BssBeeRarity.SECRET);

    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;
    private final GameObjectService gameObjects;
    private final SimulatorPlayerService<BeeSwarmPlayer> playerService;
    private final Random random;

    /**
     * @param beeTypes      the catalogue a {@code CERTAIN} egg's {@code beeType} and a random egg's
     *                      rarity roll both resolve against. The SUPPLIER rather than a bound bean,
     *                      for {@link BeeTypeAmounts}'s reason: {@code ConfigurationService} rebinds
     *                      a prefix into a fresh instance on every {@code reload()}, so a captured
     *                      bean would freeze the catalogue at boot
     * @param gameObjects   creates the give-back item, the same route {@code BssShopHandler} uses. Its
     *                      {@code allDefinitions} spans every registered config, so it resolves a
     *                      generated certain egg as readily as one of the four declared ones
     * @param playerService the only public way to put an item in an inventory;
     *                      {@code SimulatorPlayerInventory.addItem} is package-private
     * @param random        the roll. Taken as a constructor argument for {@code PollenManager}'s reason:
     *                      deterministic under test, genuinely random in production
     */
    public BssEggHatchService(ConfigSupplier<BssBeeTypeConfig> beeTypes,
                              GameObjectService gameObjects,
                              SimulatorPlayerService<BeeSwarmPlayer> playerService,
                              Random random) {
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
        this.gameObjects = Objects.requireNonNull(gameObjects, "gameObjects");
        this.playerService = Objects.requireNonNull(playerService, "playerService");
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Hatches {@code egg} into {@code player}'s roster at {@code slotIndex}.
     *
     * <p>The placement is the monolith's {@code BeeService.createBee(user, beeType, index)} exactly:
     * an index one past the end <b>appends</b>, and any other index <b>replaces</b> the bee there —
     * with the replaced bee's certain egg handed back first if its rarity is
     * {@link #RETURNABLE_RARITIES}.
     *
     * @param slotIndex the hive slot, which is the roster index: the same integer the bee chain's
     *                  {@code handle(playerId, index, bee)} is handed, and therefore the same integer
     *                  {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts} is asked about
     * @return the new bee, or empty if the hatch was refused — in which case nothing was granted and
     * the caller must not consume the egg
     */
    public Optional<BeeSwarmPlayer.BeeEntry> hatch(BssEgg egg, BeeSwarmPlayer player, int slotIndex) {
        if (egg == null || egg.getKind() == null) {
            log.warn("Refused to hatch the egg '{}': it has no kind, so nothing says which bee type it "
                    + "was meant to produce. An egg loaded from a save is normalised by "
                    + "SimulatorPlayerInitializer on login; if this is a live server the definition was "
                    + "removed from simulator.beeswarm.item.base.egg or from the generated certain-egg "
                    + "catalogue.", egg == null ? "null" : egg.getName());
            return Optional.empty();
        }
        BssBeeType chosen = switch (egg.getKind()) {
            case RANDOM -> rollByRarity(egg);
            case CERTAIN -> resolveCertain(egg);
        };
        if (chosen == null) {
            return Optional.empty();
        }
        return Optional.of(place(chosen, player, slotIndex, 0L));
    }

    /**
     * The monolith's {@code EggManager.getRandomBeeType(Rarity)}: filter by the egg's rarity, then
     * take one uniformly at random.
     *
     * <p>{@code null} rather than a throw on an empty list, and that is the whole reason this method
     * exists separately from {@code CertainEggManager}'s lookup. The monolith called
     * {@code RandomUtil.getRandomElement(types)} on the result, which on an empty list threw out of a
     * random number generator — an exception naming nothing, from an egg that had simply named a
     * rarity no bee type carries.
     */
    private BssBeeType rollByRarity(BssEgg egg) {
        if (egg.getRarity() == null) {
            log.warn("Refused to hatch the '{}' egg: it is a RANDOM egg with no rarity, so there is "
                    + "nothing to roll over. Give it a `rarity:` in simulator.beeswarm.item.base.egg, "
                    + "or make it a CERTAIN egg with a `beeType:`.", egg.getName());
            return null;
        }
        List<BssBeeType> candidates = this.beeTypes.get().getBeeTypesByRarity(egg.getRarity());
        if (candidates.isEmpty()) {
            log.warn("Refused to hatch the '{}' egg: no bee type in simulator.beeswarm.bee is {}.",
                    egg.getName(), egg.getRarity());
            return null;
        }
        return candidates.get(this.random.nextInt(candidates.size()));
    }

    /**
     * The monolith's {@code CertainEggManager.getBeeType(CertainEgg)}: the type whose name matches,
     * or nothing.
     */
    private BssBeeType resolveCertain(BssEgg egg) {
        if (egg.getBeeType() == null || egg.getBeeType().isBlank()) {
            log.warn("Refused to hatch the '{}' egg: it is a CERTAIN egg with no beeType, so there is "
                    + "nothing to hatch. A generated certain egg always has one; a hand-written "
                    + "`kind: CERTAIN` entry in simulator.beeswarm.item.base.egg might not.",
                    egg.getName());
            return null;
        }
        var byName = this.beeTypes.get().getBeeTypesByName().get(egg.getBeeType());
        if (byName == null) {
            log.warn("Refused to hatch the '{}' egg: simulator.beeswarm.bee declares no bee type "
                    + "named '{}'.", egg.getName(), egg.getBeeType());
            return null;
        }
        return byName;
    }

    /**
     * Replaces the bee at {@code slotIndex} with a random bee of {@code rarity}, <b>keeping the bond
     * the old one had</b>.
     *
     * <p>This is the monolith's {@code EggManager.transform(Rarity rarity, User user, Bee bee, boolean
     * gifted)}, which is the method {@code JellyManager.transformBee} called — so a jelly's species
     * reroll was, in the monolith, a method on the <b>egg</b> manager, not a second implementation of
     * the roster placement. That is why this lives here rather than in
     * {@link dev.matswuuu.simulator.beeswarm.item.jelly.BssJellyTransformService}: the placement rule
     * that matters is <em>"replace in place, and hand back a certain egg if the one destroyed was
     * EVENT or SECRET"</em>, and there must be exactly one of it.
     *
     * <p><b>What is NOT carried, and it is the whole of the monolith's fourth line.</b>
     * {@code EggManager.transform} did four things: pick a type, create it at the bee's index,
     * {@code beeService.increaseBond(newBee, bee.getBond())} — which is the line this method exists for
     * — and {@code beeService.giftBee(user, bee, newBee, gifted)}. The fourth merges the bee type's
     * {@code giftedBonus} stat map in or out and sets a {@code boolean} on the bee, and neither half
     * is reachable: {@link BeeSwarmPlayer.BeeEntry} is a frozen document element with no
     * {@code gifted} field and {@code ServerBee.isGifted()} is a constant {@code false}.
     *
     * @return the entry that now occupies the slot, or empty if {@code rarity} matches no bee type —
     *         in which case nothing was written and the caller must not consume the jelly
     */
    public Optional<BeeSwarmPlayer.BeeEntry> transform(BssBeeRarity rarity, BeeSwarmPlayer player,
                                                       int slotIndex) {
        return place(rarity, player, slotIndex, OptionalLong.empty());
    }

    /**
     * {@link #transform(BssBeeRarity, BeeSwarmPlayer, int)} with the index bounds checked before the
     * catalogue is asked.
     *
     * <p>The bounds check moved up out of {@link #place} for the one caller that needs it: a jelly
     * reads the bee's own bond at {@code slotIndex} <em>before</em> the roster is overwritten, and it
     * must refuse a stale index rather than carrying a bond off whatever entry happens to be there.
     */
    public Optional<BeeSwarmPlayer.BeeEntry> transform(BssBeeRarity rarity, BeeSwarmPlayer player,
                                                       int slotIndex, long bond) {
        if (slotIndex < 0 || slotIndex >= player.getBees().size()) {
            log.warn("Refused to transform bee {} of {} into a {}: their roster holds {}.",
                    slotIndex, player.getId(), rarity, player.getBees().size());
            return Optional.empty();
        }
        // Read BEFORE place() overwrites the slot, or the bond would be read off the new bee.
        return place(rarity, player, slotIndex, OptionalLong.of(Math.max(bond, 0L)));
    }

    /**
     * The one {@link #place}, and the bond it starts from.
     *
     * <p>{@link OptionalLong#empty()} is "a fresh bee", which is the hatch's meaning of bond zero and
     * the only way to say it without a fourth overload — a jelly always has the old bee's bond to
     * offer and a hatch never does.
     */
    private Optional<BeeSwarmPlayer.BeeEntry> place(BssBeeRarity rarity, BeeSwarmPlayer player,
                                                    int slotIndex, OptionalLong bond) {
        List<BssBeeType> candidates = this.beeTypes.get().getBeeTypesByRarity(rarity);
        if (candidates.isEmpty()) {
            log.warn("Refused to transform bee {} of {} into a {}: simulator.beeswarm.bee declares no "
                    + "bee type of that rarity. A jelly rolled one it cannot pay for.", slotIndex,
                    player.getId(), rarity);
            return Optional.empty();
        }
        BssBeeType chosen = candidates.get(this.random.nextInt(candidates.size()));
        long carried = bond.orElse(0L);
        return Optional.of(place(chosen, player, slotIndex, carried));
    }

    /**
     * The monolith's {@code BeeService.createBee(user, beeType, index)} placement, and the give-back
     * that came with it.
     *
     * <p><b>A new bee starts at bond {@code 0}, which is level 1, unless {@code bond} says
     * otherwise</b> — and the level is derived from whichever it is.
     * {@link BeeSwarmPlayer.BeeEntry} takes a stored {@code level} as well as a {@code bond}, and both
     * are written: the bond is authoritative and the level is a snapshot for the player's benefit, so a
     * curve change does not silently re-level everybody. The monolith's {@code Bee} had only a bond and
     * derived its level, so {@code 0} is the one value that is not a choice — and a jelly transform,
     * which carries the old bond across, is the one caller that asks for anything else.
     *
     * @return the entry that now occupies the slot, which is the appended one when the index was past
     *         the end — the caller's return value rather than a re-read of the roster, so it cannot be
     *         wrong about which entry it placed
     */
    private BeeSwarmPlayer.BeeEntry place(BssBeeType chosen, BeeSwarmPlayer player, int slotIndex,
                                          long bond) {
        List<BeeSwarmPlayer.BeeEntry> roster = player.getBees();
        BeeSwarmPlayer.BeeEntry hatched = new BeeSwarmPlayer.BeeEntry(
                chosen.getName(), BeeUtil.getBeeLevel(bond), bond);

        // `index >= size` rather than `index == size`, so an out-of-range index appends instead of
        // throwing. The monolith's `if (userBees.size() - 1 < index) userBees.add(bee)` is the same
        // test, and a slot index past the end is a client that sent a stale one rather than a bug.
        if (slotIndex >= roster.size()) {
            roster.add(hatched);
            return hatched;
        }
        BeeSwarmPlayer.BeeEntry replaced = roster.set(slotIndex, hatched);
        if (replaced != null && RETURNABLE_RARITIES.contains(rarityOf(replaced))) {
            returnCertainEgg(player, replaced);
        }
        return hatched;
    }

    /**
     * Hands back the certain egg for a bee that is about to be overwritten.
     *
     * <p>The monolith built the name inline —
     * {@code playerService.addItem(user, CERTAIN_EGG_NAME_PATTERN.formatted(oldBee.getBeeType()
     * .getName()), 1)} — and this uses {@link BssEggDefinition#certainEggName} for the same string,
     * because two {@code format} calls that have to agree are the pair a constant exists for.
     *
     * <p><b>A refused add is logged and not thrown.</b> The inventory has a per-section limit and
     * {@code addItem} answers {@code false} at it; the bee has already been replaced by the time this
     * runs, so the alternative to logging is losing the item with no trace of it.
     */
    private void returnCertainEgg(BeeSwarmPlayer player, BeeSwarmPlayer.BeeEntry replaced) {
        String name = BssEggDefinition.certainEggName(replaced.getType());
        if (this.gameObjects.getDefinition(name).isEmpty()) {
            log.warn("A {} bee named '{}' was overwritten and its certain egg '{}' could not be "
                    + "returned: no such egg is registered. It is generated from "
                    + "simulator.beeswarm.bee, so a type that exists but whose egg does not means the "
                    + "egg catalogue was not registered.",
                    rarityOf(replaced), replaced.getType(), name);
            return;
        }
        boolean added = this.playerService.addItem(player, this.gameObjects.create(name));
        if (!added) {
            log.warn("Could not give '{}' back to {} for an overwritten {} bee: their inventory is "
                    + "full. The egg was destroyed.", name, player.getId(), rarityOf(replaced));
        }
    }

    /**
     * A saved bee's rarity, answered through the catalogue, and {@code null} for a type the
     * catalogue no longer declares.
     *
     * <p>{@code null} rather than a throw, and the {@link #RETURNABLE_RARITIES} membership test treats
     * it as "do not give anything back". That is the monolith's own answer: its
     * {@code oldBee.getBeeType().getRarity()} would have thrown on a type it had lost, from inside an
     * egg use. Overwriting a bee whose type is gone cannot give back an egg for it anyway.
     */
    private BssBeeRarity rarityOf(BeeSwarmPlayer.BeeEntry entry) {
        var byName = this.beeTypes.get().getBeeTypesByName().get(entry.getType());
        return byName == null ? null : byName.getRarity();
    }

}