package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.badge.BssBadgeData;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectMap;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectService;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectStatProvider;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityData;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityGrants;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.SimulatorPlayerSettings;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The player, holding the two things Wave 1 actually plays with: the pollen a bee is carrying, and
 * the bees themselves — plus the honey, which is no longer a field, and the badges, which arrived
 * with Task 24.
 *
 * <p>Everything else the monolith's {@code User} carried - donations, boosters, quest progress,
 * settings beyond the platform's - is <b>not</b> here. The donate currency and the booster state
 * are platform-owned ({@code SimulatorPlayer.getPurchasedDonate()} and {@code StatService}), and the
 * quest, shop, battle pass and guide stores are separate documents the base class already holds. A
 * port that duplicated them would have given Beeswarm two sources of truth for the same number.
 *
 * <h2>Honey is a {@code GameResource}, and there is no second store for it</h2>
 *
 * <p>{@link #getHoney()} and {@link #setHoney(double)} below are the only honey accessors, and both are
 * views onto the {@code honey} resource in the platform's inventory document. There is no
 * {@code honey} field and no {@code honey} entry in {@link BeeSwarmPlayerDocument}.
 *
 * <p>Until the shop landed there were two stores and a test pinning that they agreed:
 * {@code BeeSwarmPlayer.honey}, a document field, and the {@code honey} {@code GameResource}, an
 * inventory entry. The field was what the economy read; the resource was what the platform's own
 * machinery read. The shop is what made them the same number — {@code ShopProductDefinition.price} is
 * a map of <em>resource</em> names, {@code SimulatorPlayerService.hasEnoughItems} and
 * {@code takeItems} read and write resources, and {@code ShopMenu.open} shows the player their
 * resources filtered by {@code ShopDefinition.paymentResources}. A shop can only spend a balance the
 * platform can see, so the balance is the resource and the field could not survive it.
 *
 * <p><b>The accessor pair is kept rather than the call sites rewritten</b>, and the reason is the
 * freeze: both pay sites live in packages this wave may not edit — {@code user/PollenManager} and
 * {@code hive/PollenConversionService} — and both call
 * {@code player.setHoney(player.getHoney() + honey)}. The delegation is what makes that line correct
 * without touching either file. A future wave that lifts the freeze and wants
 * {@code addHoney(BigNumber)} may add it, but it should not remove these two: the funnel's
 * arithmetic is {@code double} throughout, so the accessor boundary is where the platform's
 * {@code BigNumber} arrives, and hiding that behind one method would be a second place the two
 * number systems meet.
 *
 * <h2>What a missing {@code honey} resource does, and why it is a log rather than a throw</h2>
 *
 * <p>{@code getHoney()} answers {@code 0} and {@code setHoney} writes nothing, both after an
 * {@code error} line naming the file to fix. A throw would be the better failure in isolation, but
 * both pay sites run inside the tick loop, where {@code SafeScheduler.guard} catches
 * {@code Throwable}: the throw would abort the <em>rest</em> of the tick, so every other bee and
 * every other player is skipped for one player's missing config entry. A config defect should cost a
 * log line, not a tick. {@code CollectionProgressBridge.creditResource} makes the same argument for
 * the same cause.
 *
 * <p>It is also unreachable in production, which is the stronger half.
 * {@code SimulatorPlayerInitializer.initializeData} walks every
 * {@code GameResourceDefinition} in {@code simulator.resource} and hands any player who lacks one a
 * resource seeded from {@code initialResources}, so the only way to reach this branch is a
 * {@code resource.yml} that does not declare {@code honey} — which
 * {@code CollectionProgressBridgeTest.theShippedResourceConfigDeclaresTheHoneyResourceItCredits}
 * fails the build on.
 *
 * <h2>{@code createInventory()} and {@code createSettings()} run before this constructor</h2>
 *
 * <p>{@code SimulatorPlayer}'s constructor assigns {@code inventory} and {@code settings} from the
 * two abstract factory methods, so both are called before the body below runs and before any field
 * declared here is assigned. They may therefore only return a fresh instance and must never read
 * {@code pollen}, {@code honey} or {@code bees}. Reading them would see {@code null} or
 * {@link Boolean#FALSE} depending on when the read happened, which is not a bug you can reproduce.
 *
 * <h2>Why the equipment StatProvider is registered here and not in {@code BssEquipment}</h2>
 *
 * <p>{@link BeeSwarmPlayerInventory#getEquippedStats()} is this player's one stat source registered
 * <em>at construction</em>, and it has to be handed to
 * {@code SimulatorPlayer.registerStatProvider} exactly once. The obvious alternative — register a
 * provider inside {@code equip} — is a leak: {@code SimulatorPlayer} keeps providers in a
 * {@code Set<StatProvider>} and offers no {@code unregisterStatProvider}, so one per equip would
 * accumulate for the life of the player. The constructor is the only place that runs once per
 * player and has a {@link BeeSwarmPlayerInventory} to read: the base constructor assigns
 * {@code inventory} before this body, so the cast-free {@code getInventory().getEquippedStats()}
 * below is already safe, and it is a lambda so nothing is read at registration time anyway.
 *
 * <p>{@code BssEquipment} therefore only invalidates the stat cache on a change, which is the
 * other half of the same contract — {@code getStatValue} caches its composed value, so a provider
 * that can change without the provider set changing needs the cache dropped by hand.
 *
 * <p><b>The badge provider is the one Beeswarm stat source that is <em>not</em> registered here,
 * and the constructor's own comment says why.</b> It needs the badge catalogue, which is a config
 * prefix, and this constructor is reached from {@code BeeSwarmPlayerDocument.createPlayer} with
 * nothing but a UUID.
 *
 * <p><b>The effect provider is the fourth, and it is registered here for the badge's reason
 * inverted.</b> An effect needs no catalogue — only this player — so the constructor is sufficient,
 * and it is the one place that runs exactly once per player and has the map to read. Its state is
 * {@link #effects}, which is the monolith's {@code User.effects}.
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class BeeSwarmPlayer extends SimulatorPlayer {

    /**
     * The {@code GameResource} the honey balance lives on, and the name
     * {@code configs/resource.yml} has to declare for {@link #getHoney()} to read anything.
     *
     * <p><b>A bare string, and nothing in the compiler holds it to the YAML.</b> It is the same kind
     * of contract as {@link dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge#HONEY_EARNED_RESOURCE}
     * — the counter beside it — and the two are deliberately two constants in two packages rather
     * than one in a third: a {@code player} class depending on {@code quest} to name a currency would
     * be the wrong direction, and the composition root exists to keep such a bundle out of a
     * 27-argument constructor rather than to become one. So
     * {@code BssShopTest.thePlayerAndTheBridgeNameTheSameTwoResources} pins that the two names the
     * two resources a currency needs and that {@code resource.yml} declares both.
     */
    public static final String HONEY_RESOURCE = "honey";

    /** Pollen in flight, in the units the gather chain produces. */
    private double pollen;

    /**
     * Final on purpose, so the list identity survives the round trip and {@code document.read()}
     * can refill it in place. A mutable list would also let a caller swap the whole list out from
     * under the document's back; adding to it is the only mutation the game needs.
     */
    private final List<BeeEntry> bees = new ArrayList<>();

    /**
     * Badge progress, keyed by badge name, and the badge service's per-player state.
     *
     * <p>The monolith's {@code User.badges} — a {@code Map<String, BadgeData>} on the player, and
     * the only place a badge's rank and progress lived there too. Persisted by
     * {@link BeeSwarmPlayerDocument} beside the pollen and the bees.
     *
     * <p><b>It is a counter, and that is a design decision this slice had to make before writing
     * anything.</b> Every one of the twenty-three badges counts a monotonically accumulating
     * quantity, and the platform's only state-derived requirement mechanism reads a
     * <em>balance</em> — a badge driven that way reopens the moment the player spends the currency.
     * The same reasoning is why Task 4 declared {@code honey-earned} beside {@code honey}, and it
     * is why no counter resource is declared here: this map <em>is</em> the counter, and the one
     * requirement whose counter already exists as a platform resource
     * ({@code makehoney}'s) reads the same number.
     * {@link dev.matswuuu.simulator.beeswarm.badge.BssBadgeService} has the argument in full.
     *
     * <p>Final, and a {@code LinkedHashMap}, for {@link #bees}'s reason — the document refills it in
     * place rather than replacing it, and insertion order is the catalogue's order, so a menu
     * listing the badges does not have to sort them.
     */
    private final Map<String, BssBadgeData> badges = new LinkedHashMap<>();

    /**
     * The player's running effects — the monolith's {@code User.effects}, an {@code EffectMap} on
     * the player and the only place an effect lived there.
     *
     * <p>On the player rather than in a service, and that is the same decision {@link #bees} and
     * {@link #badges} record: this is per-player state the document has to refill, so it belongs
     * beside them. A service holding {@code Map<UUID, BssEffectMap>} would be a second owner of the
     * same thing with no second writer.
     *
     * <p>Initialised with the <b>system clock</b>, and it does not hold a clock at all — see
     * {@link BssEffectMap}'s class comment for the two doors time comes through instead, and
     * {@link BssEffectService} for why a clock cannot be handed to the provider this map feeds.
     */
    private final BssEffectMap effects = new BssEffectMap();

    /**
     * When each structure may next be pressed, as an absolute epoch millisecond deadline, keyed by
     * structure id. The monolith's {@code User.cooldownMap}, verbatim in shape and in key.
     *
     * <p>On the player and beside {@link #effects} for {@link #effects}' reason: it is per-player
     * state the document has to refill, so there is one owner.
     *
     * <p><b>It is persisted, and that is the load-bearing part.</b> The monolith's
     * {@code cooldownMap} was a field on the Mongo {@code @Document User}, so a one-hour booster
     * cooldown survived a reconnect. An in-session map would not: the cheapest exploit in this game
     * would be to press {@code booster-red}, log out, log in, press it again. So it rides
     * {@link dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument} beside the
     * pollen, and the wall-clock deadline is stored rather than a remaining duration so a save taken
     * four hours ago comes back as a cooldown that has already lapsed.
     *
     * <p>Absolute deadlines also mean the map never needs pruning: an entry whose deadline has
     * passed reads as {@code next - now <= 0} and is not a cooldown. See
     * {@link dev.matswuuu.simulator.beeswarm.structure.StructureService} for the one-second grace
     * the monolith's check had and what it was for.
     */
    private final Map<String, Long> structureCooldowns = new LinkedHashMap<>();

    /**
     * The blocks of every easter bunny this player has already found, as
     * {@link org.bukkit.Location#toBlockKey()} longs. The monolith's
     * {@code User.celebrationDataMap.get("easter").found}, flattened.
     *
     * <p>On the player and beside {@link #structureCooldowns} for that field's reason: per-player
     * state the document has to refill, so there is one owner.
     *
     * <p><b>Persisted, and that is the load-bearing part.</b> The monolith held the same set in the
     * Mongo {@code @Document User}, so a bunny already found stayed found across a reconnect. An
     * in-session set would not, and the exploit is cheaper than the structure cooldown's: log out,
     * log in, click the bunnies again, get {@code certain-egg-easter} again. So it rides
     * {@link dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument}.
     *
     * <p><b>Persisting it is also what makes the reward once-ever rather than once-per-run.</b> The
     * shipped window closed in May 2025, so the next easter is a future config edit; a player whose
     * saved set already holds every bunny location finds each one "already found" and is not paid
     * twice.
     * {@link dev.matswuuu.simulator.beeswarm.celebration.easter.CelebrationEasterManager} has the
     * full argument.
     *
     * <p><b>A bare set, not the monolith's {@code Map<String, CelebrationData>}.</b> That map was
     * polymorphic over an abstract {@code CelebrationData} so it could hold one data class per
     * celebration; there is exactly one celebration and the one implementer had no field but this
     * set, so the two-level lookup became one. The key {@code "easter"} survives as
     * {@code CelebrationEasterManager.NAME}, where it is the celebration's name rather than a map
     * key.
     *
     * <p>A {@link LinkedHashSet} for {@link #badges}' reason: the document refills it in place
     * rather than replacing it, so the set instance is the live one. The order is block-key order,
     * which nothing reads — {@code onFound} only asks {@code size()} and {@code contains}.
     */
    private final Set<Long> celebrationBunniesFound = new LinkedHashSet<>();

    public BeeSwarmPlayer(UUID id) {
        super(id);
        // The base class has already registered its aura and active-pet providers, and assigned
        // `inventory`. This is the third and last of them. Read lazily - the equipment map is
        // restored from the document after this constructor, in BeeSwarmPlayerDocument.read().
        //
        // The badge provider is NOT registered here, and the asymmetry is load-bearing: it needs the
        // badge catalogue, which is a registered config prefix, and a player's constructor is
        // reached from BeeSwarmPlayerDocument.createPlayer with nothing but a UUID. It is
        // registered by BssBadgeService.register from SimulatorPlayerInitializer.initializeData
        // instead, which is the platform's own per-player hook and the one the composition root
        // exists to reach.
        registerStatProvider(() -> getInventory().getEquippedStats());

        // The EFFECT provider, the fourth and final one. Here rather than from
        // initializeData for the badge's reason inverted: an effect needs no config, only this
        // player, so the constructor is enough - and this is the only place that runs exactly once
        // per player and has the map to read. Registering one per effect would accumulate for the
        // life of the player, because SimulatorPlayer keeps its providers in a Set and offers no
        // unregisterStatProvider; read off the resolved 1.0.0-SNAPSHOT jar with javap -p, which is
        // where BssEffectStatProvider's class comment records it too.
        //
        // A lambda and not a BssEffectStatProvider instance, for the reason the line above is a
        // lambda: nothing is read at registration time, and the effect map is still empty.
        registerStatProvider(() -> getEffects().activeStats());
    }

    /**
     * The player's honey balance, in the units the funnel and the hive paid it in: a {@code double}
     * off a {@link dev.matswuuu.simulator.number.BigNumber}.
     *
     * <p>The conversion is lossy in the only direction the game can reach, and it is the same one
     * the field made: {@code PollenManager} and {@code PollenConversionService} compute honey as
     * {@code double} and this is where that double becomes a {@code BigNumber}. A balance past
     * {@code 2^53} would round, and the largest honey price the monolith shipped is
     * {@code 25_000_000_000}.
     *
     * <p>Zero when the player holds no such resource. See the class comment for why that is quiet
     * here and loud one call later in {@link #setHoney(double)}.
     */
    public double getHoney() {
        var resource = getResource(HONEY_RESOURCE);
        if (resource.isEmpty()) {
            return 0.0;
        }
        return resource.get().getValue().toDouble();
    }

    /**
     * Sets the honey balance to an absolute amount.
     *
     * <p>Absolute rather than additive because that is the contract the two pay sites were written
     * against — {@code setHoney(getHoney() + honey)} — and a method with the same name and a
     * different meaning would silently double every collection.
     *
     * <p>Does nothing, after an {@code error}, when the player holds no {@code honey} resource.
     * Writing a balance that is not there would have to create one, and the only way to create a
     * {@code GameResource} the platform would accept is to fabricate it outside
     * {@code GameObjectService} — with no definition, so no display name, no texture and no
     * validation — and to do it from a class that has no {@code GameObjectService}. Logging is the
     * honest answer, and the cause is a config defect the build already gates on.
     */
    public void setHoney(double honey) {
        var resource = getResource(HONEY_RESOURCE);
        if (resource.isEmpty()) {
            log.error("Player {} holds no '{}' resource, so {} honey was not banked. Add a resource "
                            + "named '{}' to configs/resource.yml - SimulatorPlayerInitializer seeds "
                            + "every declared resource on login, so a player without one is a config "
                            + "that does not declare it.",
                    getId(), HONEY_RESOURCE, honey, HONEY_RESOURCE);
            return;
        }
        resource.get().setValue(new BigNumber(honey));
    }

    /**
     * Whether this player has a passive ability switched on.
     *
     * <p>The monolith's {@code User.hasPassiveAbility}, same name and same meaning, and the only one
     * of its four passive methods that survives: {@code addPassiveAbility} and
     * {@code removePassiveAbility} mutated a {@code @Transient Map} that is not kept here, so there
     * is nothing to mutate. See {@link PassiveAbilityGrants} for why nothing is kept.
     *
     * <p>A delegate rather than the rule, so the call sites read the way the monolith's did
     * ({@code gamePlayer.hasPassiveAbility(PassiveAbility.FROST_WALK)}) and the rule has exactly one
     * home — {@link dev.matswuuu.simulator.beeswarm.passive.WalkingPassiveService} and
     * {@link PassiveAbilityService} both call this rather than the static, so there is one name at the
     * call sites and one implementation.
     *
     * <p><b>Answers {@code false} for every player on a live server today</b>, and the reason is not
     * this method: a passive needs six of seven modifier slots on one equipped item to name it, and
     * the only producer of an attached modifier is
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService#attach}, whose callers
     * were client payloads. That is the same state the modifier <em>stats</em> are in.
     */
    public boolean hasPassiveAbility(PassiveAbility ability) {
        return PassiveAbilityGrants.hasPassiveAbility(this, ability);
    }

    /**
     * Every passive this player has, in the enum's declaration order. The monolith's
     * {@code User.getPassiveAbilities()}, which was Lombok's accessor over its
     * {@code passiveAbilities} map's key set.
     *
     * <p>Derived on every call; see {@link #hasPassiveAbility(PassiveAbility)} for why nothing is
     * cached.
     */
    public Set<PassiveAbility> getPassiveAbilities() {
        return PassiveAbilityGrants.active(this);
    }

    /**
     * One passive's data, or {@code null} when the player does not have it. The monolith's
     * {@code User.getPassiveAbility}, whose {@code null} answer
     * {@code dev.matswuuu.beeswarm.passive.soul.FlowerSoulService#addSoul} was written against
     * ({@code if (soulAbility == null) return;}).
     *
     * <p><b>A fresh object per call rather than a stored one</b>, because nothing stores one — see
     * {@link PassiveAbilityData} for the grep establishing that nothing in the monolith wrote one
     * either, except the soul service.
     */
    public PassiveAbilityData getPassiveAbility(PassiveAbility ability) {
        return PassiveAbilityGrants.data(this, ability);
    }

    /**
     * The base {@code CAPACITY} stat — the amount {@code stat.yml} calls "how much pollen the
     * hive holds before conversion" — and nothing else.
     *
     * <p>It is <b>not</b> the final capacity. {@code CAPACITY_MULTIPLIER} is declared {@code type:
     * percent}, and a percent stat is a fraction the platform does not apply for you: see
     * {@code BeeStatNames}, where a caller wanting a bonus must apply {@code 1 + value} itself. So
     * the multiplier is the caller's to read and combine. Folding it in here would hide a stat
     * that the stat screens also show raw, and make the two disagree.
     *
     * <p>There is no field for any of it: {@code StatService} builds the stats from
     * {@code simulator.stat} at boot and {@link #registerStat} adds to them, so the values belong
     * to the stat system rather than to this object. Reading before anything registered the name
     * throws {@code IllegalStateException} by design — {@code StatRegistry.register} is what turns
     * that into a named startup failure instead of a per-player one.
     */
    public double getCapacity() {
        return getStatValue(BeeStatNames.CAPACITY).toDouble();
    }

    @Override
    public SimulatorPlayerInventory createInventory() {
        return new BeeSwarmPlayerInventory();
    }

    /**
     * The inventory, narrowed to Beeswarm's, so the equipment map is reachable without a cast at
     * every call site. The platform's own {@code StatHolder.getSettings()} narrows the same way, for
     * the same reason.
     *
     * <p>The cast cannot fail. {@link #createInventory()} is the only thing that ever constructs
     * one, {@code SimulatorPlayer}'s constructor is its only other writer, and
     * {@code PlayerInventoryDocument.to} rebuilds through {@code createInventory()} — so every
     * instance this player can hold came from here. A future subclass that overrode
     * {@code createInventory()} with a foreign type would fail loudly at the first
     * {@code getEquipment()}, which is the outcome to want.
     */
    public BeeSwarmPlayerInventory getInventory() {
        return (BeeSwarmPlayerInventory) super.getInventory();
    }

    /**
     * The platform's own settings, un-subclassed. {@code SimulatorPlayerSettings} and
     * {@code PlayerSettingsDocument} are both concrete, so a Beeswarm subclass would be two empty
     * classes guarding nothing. The wave that adds a Beeswarm setting adds both here, in one move.
     */
    @Override
    public SimulatorPlayerSettings createSettings() {
        return new SimulatorPlayerSettings();
    }

    @Override
    public SimulatorPlayerDocument<? extends SimulatorPlayer> toDocument() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(this);
        return document;
    }

    /**
     * One owned bee.
     *
     * <p>Mutable with a no-arg constructor because it is a Jackson document element: the load path
     * calls {@code objectMapper.convertValue(document.toMap(), getDocumentClass())}, which
     * constructs entries reflectively, so an immutable, record-shaped entry would not survive the
     * round trip. {@link #copy()} is how the document takes a value snapshot instead of aliasing
     * the player's live instance - see {@code BeeSwarmPlayerDocument} for why that is a choice
     * rather than a thread-safety measure.
     *
     * <p>{@code type} is the bee species key as it appears in the bee config. {@code level} is
     * derived from {@code bond} by the bond curve; both are stored so a curve change does not
     * silently rewrite every existing player's bees. {@code bond} is the authoritative progress
     * value and is what {@code BeeUtil.getBeeLevel(long)} reads.
     */
    @Data
    public static class BeeEntry {

        private String type;
        private int level;
        private long bond;

        public BeeEntry() {
        }

        public BeeEntry(String type, int level, long bond) {
            this.type = type;
            this.level = level;
            this.bond = bond;
        }

        /**
         * A detached duplicate, so a document never shares a {@code BeeEntry} with a player and a
         * later change to one is not visible through the other.
         */
        public BeeEntry copy() {
            return new BeeEntry(type, level, bond);
        }

    }

}
