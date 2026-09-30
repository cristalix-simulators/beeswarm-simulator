package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.SimulatorPlayerSettings;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The player, holding the three things Wave 1 actually plays with: the pollen a bee is carrying,
 * the honey the player has converted, and the bees themselves.
 *
 * <p>Everything else the monolith's {@code User} carried - donations, boosters, quest progress,
 * settings beyond the platform's - is <b>not</b> here. The donate currency and the booster state
 * are platform-owned ({@code SimulatorPlayer.getPurchasedDonate()} and {@code StatService}), and the
 * quest, shop, battle pass and guide stores are separate documents the base class already holds. A
 * port that duplicated them would have given Beeswarm two sources of truth for the same number.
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
 * <p>{@link BeeSwarmPlayerInventory#getEquippedStats()} is this player's one Beeswarm stat source,
 * and it has to be handed to {@code SimulatorPlayer.registerStatProvider} exactly once. The
 * obvious alternative — register a provider inside {@code equip} — is a leak:
 * {@code SimulatorPlayer} keeps providers in a {@code Set<StatProvider>} and offers no
 * {@code unregisterStatProvider}, so one per equip would accumulate for the life of the player.
 * The constructor is the only place that runs once per player and has a
 * {@link BeeSwarmPlayerInventory} to read: the base constructor assigns {@code inventory} before
 * this body, so the cast-free {@code getInventory().getEquippedStats()} below is already safe,
 * and it is a lambda so nothing is read at registration time anyway.
 *
 * <p>{@code BssEquipment} therefore only invalidates the stat cache on a change, which is the
 * other half of the same contract — {@code getStatValue} caches its composed value, so a provider
 * that can change without the provider set changing needs the cache dropped by hand.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BeeSwarmPlayer extends SimulatorPlayer {

    /** Pollen in flight, in the units the gather chain produces. */
    private double pollen;

    /** Honey banked by conversion. Nothing spends it in Wave 1; it is the score the waves build. */
    private double honey;

    /**
     * Final on purpose, so the list identity survives the round trip and {@code document.read()}
     * can refill it in place. A mutable list would also let a caller swap the whole list out from
     * under the document's back; adding to it is the only mutation the game needs.
     */
    private final List<BeeEntry> bees = new ArrayList<>();

    public BeeSwarmPlayer(UUID id) {
        super(id);
        // The base class has already registered its aura and active-pet providers, and assigned
        // `inventory`. This is the third and last of them. Read lazily - the equipment map is
        // restored from the document after this constructor, in BeeSwarmPlayerDocument.read().
        registerStatProvider(() -> getInventory().getEquippedStats());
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
