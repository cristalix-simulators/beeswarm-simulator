package dev.matswuuu.simulator.beeswarm.player.persistence;

import dev.matswuuu.simulator.beeswarm.effect.BssEffectContainerDocument;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectMap;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectService;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.item.modifier.AttachedItemModifiers;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import dev.matswuuu.simulator.settings.persistence.PlayerSettingsDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * What Beeswarm adds to the platform's player document: the pollen, the bees, the equipment, the
 * socketed item modifiers, the running effects, the structure cooldowns and the found easter
 * bunnies.
 *
 * <p>The base {@code SimulatorPlayerDocument} owns the id, inventory, settings, donate, statistics,
 * quest/shop/battle-pass stores and the aura/pet selection; {@link #write} and {@link #read} delegate
 * to it first and then apply this class's three fields. The base's {@code read()} returns the
 * populated player - there is no {@code readTo(player)} - so overriding means calling
 * {@code super.read()} and finishing the job on the result, exactly as
 * {@code AlienSimulatorPlayerDocument} does.
 *
 * <p><b>There is no {@code honey} field here, and that is the point of the shop wave.</b> Honey is
 * a {@code honey} {@code GameResource}, which is a {@code GameObject}, which the base class already
 * persists through {@code PlayerInventoryDocument} → {@code GameObjectDocument.from} →
 * {@code GameResourceDocument}, and restores through the same route before {@link #read()}'s body
 * runs. So a second copy here was a second number to keep in step, and the shop is what stopped it
 * being one: {@code ShopProductDefinition.price} is a map of resource names, so a shop can only
 * spend a balance the platform can see. {@code BeeSwarmPlayer.getHoney()} and
 * {@code setHoney(double)} are views onto that resource now.
 *
 * <p><b>A stored {@code {"honey": 7.25}} is read as an absent key and ignored.</b> Nothing in this
 * class looks for it, and that is deliberate: nothing has ever been written under that key by a
 * build that could spend honey, because until this wave the shop did not exist. Jackson is
 * configured by the plugin's own {@code ObjectMapperModule}, and a document that no longer declares
 * a property is not an error there.
 *
 * <p><b>{@code equipment} has no platform counterpart, which is why it is here.</b>
 * {@code PlayerInventoryDocument} persists the item multimap and nothing else, so the
 * slot-to-name map on {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory} would
 * be lost on every restart without this field — the monolith kept it on {@code User} as
 * {@code Map<EquipmentKey, String>} and there was nowhere else for it to go. It is applied in
 * {@link #read()} <em>after</em> {@code super.read()}, because the base's read is what installs the
 * freshly created inventory the map belongs to.
 *
 * <h2>Both directions copy — a policy about what a document means, not a thread-safety measure</h2>
 *
 * <p>{@link #write} snapshots each {@link BeeSwarmPlayer.BeeEntry} and {@link #read} makes new
 * ones, so neither side aliases the other's bees. That is a <em>choice</em>, and it is worth being
 * precise about why, because the obvious justification is false. {@code MongoModule.serialize()}
 * calls {@code toDocument()} and {@code writeValueAsString(document)} on two adjacent lines, from
 * the lambda handed to {@code setCacheUpdateHandler}, which {@code BukkitScheduler} runs
 * synchronously on the main thread. The document never crosses a thread boundary and nothing can
 * mutate the player mid-serialise.
 *
 * <p>The base class in fact aliases {@code purchasedDonate} and {@code statistics} by reference
 * across that same window, so this field is already inconsistent with what the platform does
 * elsewhere. It is inconsistent on purpose: a bee's bond is the one value a player would notice
 * coming back, because losing it is a regression and gaining it is a bug that reads as a gift.
 * A wave that adds a field here should make the same decision deliberately rather than by default.
 *
 * <p><b>The equipment map is copied for a second, real reason</b>, which the bees do not have:
 * the map is not only a value, it is the live inventory's. Aliasing it would let a document that a
 * save is still reading observe an {@code equip} that happened in between, so {@code write} hands
 * over a fresh {@link EnumMap} and {@code read} installs one.
 *
 * <p><b>{@code itemModifiers} is copied twice over, on both sides.</b> Its values are mutable
 * {@link AttachedItemModifiers} whose inner {@code Map<Integer, UUID>} {@code BssModifierService.attach}
 * writes in place, so aliasing them would put the live object in a save - and would install, on
 * read, a map the running player already holds entries in.
 *
 * <h2>And the badge map that was here is gone</h2>
 *
 * <p>The badge system was removed, and with it this document's {@code badges} field — the third
 * store this class has lost, the second of them a removal rather than an addition.
 * {@link BeeSwarmPlayerDocumentTest#thereIsNoBadgesFieldOnThisDocumentAnymore()} is the assertion,
 * and it is deliberately the shape of the honey removal's: no migration, no data step, no guard in
 * {@link #read()}.
 *
 * <p><b>Documents already written keep their {@code badges} subtree, and that is the whole
 * decision.</b> Jackson is configured by the plugin's own {@code ObjectMapperModule} without
 * {@code FAIL_ON_UNKNOWN_PROPERTIES}, so a stored {@code {"badges": {...}}} is read as an absent key
 * and ignored — the identical claim {@link #honey} carried for its own removal, and the identical
 * good failure: a player whose stored document still names twenty-three badges logs in and plays
 * the game they had already earned. Whether the stale key survives their next save depends on how
 * {@code ru.cristalix.core}'s {@code PlayerDataService} applies a whole-document serialisation, which
 * is a server-only artifact {@code AGENTS.md} forbids on the test classpath; it is not a
 * correctness question either way, because the key is unreadable by construction.
 *
 * <p><b>What it cost, stated rather than hidden.</b> Every badge sat at {@code JUNIOR} with a
 * progress of zero for the whole life of the system — no production caller of
 * {@code BssBadgeService.record} ever existed, only two lines in a javadoc example — so no player
 * had a rank or a bonus to lose. See {@code task-65-remove-badges-report.md} for the full audit.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BeeSwarmPlayerDocument extends SimulatorPlayerDocument<BeeSwarmPlayer> {

    private double pollen;
    private List<BeeSwarmPlayer.BeeEntry> bees = new ArrayList<>();
    private Map<EquipmentSlot, String> equipment = new EnumMap<>(EquipmentSlot.class);

    /**
     * The modifiers socketed into each equipped item, by modifier slot index.
     *
     * <p>Added by the modifier slice, and it is a plain addition rather than a migration: a document
     * written before this field existed has no such key, {@link #read()} installs an empty
     * {@link EnumMap}, and the player's modifiers simply come back un-attached rather than
     * throwing. That is the good failure — it costs a player their socketed modifiers until they
     * re-attach them, and it costs nothing at all for the save format.
     *
     * <p>Copied for {@link #equipment}'s reason and one more: the {@link AttachedItemModifiers}
     * values are <em>mutable</em> — {@code BssModifierService.attach} puts a slot into the live
     * instance's map — so a document that aliased them would be holding objects a running player is
     * writing to, and {@code read} would install maps the player already had entries in. So
     * {@link #write} hands over fresh {@link AttachedItemModifiers} with fresh inner maps and
     * {@link #read} installs a fresh {@link EnumMap}.
     */
    private Map<EquipmentSlot, AttachedItemModifiers> itemModifiers = new EnumMap<>(EquipmentSlot.class);

    /**
     * The player's running, <em>saveable</em> effects, one row per container.
     *
     * <p>Added by the effect slice, and it is a plain addition rather than a migration: a document
     * written before this field existed has no such key, {@link #read()} installs nothing, and the
     * player simply has no effects — the same good failure {@link #itemModifiers} records.
     *
     * <p><b>Only the {@code shouldBeSaved} half is here</b>, so the list is
     * {@code player.getEffects().persisted()} rather than {@code values()}. The monolith's
     * {@code EffectMap} made exactly this distinction ({@code effects} versus {@code dirtyEffects});
     * an ability's boost is {@code shouldBeSaved() == false} and an unsaved container that came
     * back would be a buff the player never earned again.
     *
     * <p><b>The wall-clock window is stored</b> — {@code start} and {@code end}, on
     * {@link BssEffectContainerDocument}. That is the whole reason an effect is persisted: a
     * 1200-second super-smoothie has to come back with the 600 seconds it had left, and
     * {@link BssEffectMap}'s constructor does not restart it. What it does do is
     * {@link BssEffectService#restore} below, which is the monolith's
     * {@code EffectService.onModLoaded} {@code removeIf(isEnded)} and the only thing standing
     * between a save taken three hours ago and a permanent buff.
     */
    private List<BssEffectContainerDocument> effects = new ArrayList<>();

    /**
     * When each structure may next be pressed, keyed by structure id — the monolith's
     * {@code User.cooldownMap}, and the fourth thing this document carries that the monolith stored
     * on the same Mongo {@code User}.
     *
     * <p>A plain addition rather than a migration, so a document written before the structure slice
     * has no such key and {@link #read()} installs nothing: the player may press any structure
     * immediately, which is the good failure. The wall-clock deadline is stored rather than a
     * remaining duration, so a save taken before a deadline comes back as a cooldown that has
     * already lapsed instead of a fresh one — the same reasoning {@link #effects} records.
     *
     * <p>Not persisted per-structure-type, so a structure id that no longer exists keeps its row.
     * That is deliberate: pruning on read would need the structure catalogue this document has no
     * business knowing about, and a stale key is one unreachable entry.
     */
    private Map<String, Long> structureCooldowns = new LinkedHashMap<>();

    /**
     * The blocks of every easter bunny the player has found, as {@code Location.toBlockKey()} longs.
     * The monolith's {@code User.celebrationDataMap.get("easter").found}, flattened — see
     * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer#getCelebrationBunniesFound()}
     * for why the polymorphic map became one set.
     *
     * <p><b>Added by the celebration slice, and it is a plain addition rather than a migration</b>,
     * for {@link #structureCooldowns}' reason: a document written before this slice has no such key
     * and {@link #read()} installs an empty set, so the player simply has found no bunnies yet —
     * which is the good failure, and the safe one. It is the safe one because the reward
     * {@link dev.matswuuu.simulator.beeswarm.celebration.easter.CelebrationEasterManager} grants on
     * completing the set is keyed off the set being complete, so an empty one means the player can
     * still earn it rather than has already earned it.
     *
     * <p>Copied for {@link #structureCooldowns}' reason: the player's set is live and the document's
     * is not, so an alias would let a save observe a click that happened after it was taken. The
     * values are immutable {@code Long}s, so a shallow copy of the entries is a deep copy. The
     * {@code null} guard in {@link #read()} is for the other direction, where Jackson can hand this
     * document a null — {@code @Data} generates a public setter, so a stored
     * {@code {"celebrationBunniesFound": null}} calls it rather than leaving the key absent.
     */
    private Set<Long> celebrationBunniesFound = new LinkedHashSet<>();

    @Override
    protected BeeSwarmPlayer createPlayer(UUID playerId) {
        return new BeeSwarmPlayer(playerId);
    }

    /**
     * The platform's own settings document, un-subclassed, for the same reason
     * {@code BeeSwarmPlayer.createSettings()} returns the platform's own settings: both classes are
     * concrete, so a Beeswarm subclass would be an empty type that only has to be kept in step.
     */
    @Override
    protected PlayerSettingsDocument<?> createSettings() {
        return new PlayerSettingsDocument<>();
    }

    @Override
    public void write(BeeSwarmPlayer simulatorPlayer) {
        super.write(simulatorPlayer);
        this.pollen = simulatorPlayer.getPollen();
        this.bees = simulatorPlayer.getBees().stream()
                .map(BeeSwarmPlayer.BeeEntry::copy)
                .collect(Collectors.toCollection(ArrayList::new));
        this.equipment = new EnumMap<>(simulatorPlayer.getInventory().getEquipment());
        // Two levels, both copied: the outer EnumMap because the player's is live, and each
        // AttachedItemModifiers because BssModifierService.attach mutates the inner Map<Integer, UUID>
        // in place. Copying only the outer map would alias every inner one.
        this.itemModifiers = new EnumMap<>(EquipmentSlot.class);
        simulatorPlayer.getInventory().getItemModifiers().forEach((slot, attached) -> {
            if (attached == null) {
                return;
            }
            AttachedItemModifiers copy = new AttachedItemModifiers();
            copy.setItemName(attached.getItemName());
            copy.setSlots(new LinkedHashMap<>(attached.getSlots()));
            this.itemModifiers.put(slot, copy);
        });
        // `persisted()`, not `values()`: an unsaved effect is real for this session and must not
        // come back on the next login. Each row is a fresh document holding its own StatDocuments,
        // so a save can never alias the live container's Stat instances - the same reason the bees
        // and the equipment map are both copied here.
        this.effects = BssEffectContainerDocument.fromAll(simulatorPlayer.getEffects().persisted());
        // Copied rather than handed over: the player's map is live and the document's is not, so an
        // alias would let a save observe a press that happened after it was taken. The values are
        // immutable Longs, so a shallow copy of the entries is a deep copy. No null guard, because
        // the player's field is final and initialised - the guards in #read are for the other
        // direction, where Jackson can hand this document a null.
        this.structureCooldowns = new LinkedHashMap<>(simulatorPlayer.getStructureCooldowns());
        // Copied for structureCooldowns' reason: the player's set is live, so an alias would let a
        // save observe a bunny click that happened after the save was taken. Immutable Long values,
        // so a shallow copy of the entries is a deep copy.
        this.celebrationBunniesFound = new LinkedHashSet<>(simulatorPlayer.getCelebrationBunniesFound());
    }

    /**
     * {@code bees} may be null even though the field initialiser is not: {@code @Data} generates a
     * public {@code setBees}, and a stored {@code {"bees": null}} makes Jackson call it with null
     * rather than leave the key absent. The initialiser only covers an <em>absent</em> key, so this
     * guard is the other half. {@code equipment} gets the same guard for the same reason, and it
     * matters more: a null here would throw NPE out of {@code new EnumMap<>(null)} on the next
     * equip rather than at load, which is a worse place to find out.
     *
     * <p><b>No field here needs a {@code null} guard for the badge map, because there is no badge
     * map.</b> A document written before the badge system existed carries no such key at all, and
     * one written before it was removed carries a key this class no longer declares — which Jackson
     * reads as an absent key rather than as a null, because {@code FAIL_ON_UNKNOWN_PROPERTIES} is
     * off. The class comment says so at length; there is nothing here to guard.
     */
    @Override
    public BeeSwarmPlayer read() {
        BeeSwarmPlayer player = super.read();
        player.setPollen(this.pollen);
        // Honey is not set here on purpose: super.read() has already restored the `honey`
        // GameResource from PlayerInventoryDocument, and BeeSwarmPlayer.getHoney() reads that.
        // Writing an absolute value over it would clobber a balance the base class just restored.
        player.getBees().clear();
        List<BeeSwarmPlayer.BeeEntry> source = this.bees == null ? List.of() : this.bees;
        for (BeeSwarmPlayer.BeeEntry bee : source) {
            player.getBees().add(bee.copy());
        }
        // super.read() installed the inventory createInventory() built, so this is the one map
        // instance the player will use. Replaced wholesale rather than mutated: the document's map
        // belongs to the document, and the player's belongs to the player.
        player.getInventory().setEquipment(this.equipment == null
                ? new EnumMap<>(EquipmentSlot.class)
                : new EnumMap<>(this.equipment));
        // Deep-copied rather than handed over, for #write's reason: the values are mutable and
        // attach mutates them, so an alias would let a save observe an attach that happened in
        // between - and would install maps this document already holds.
        EnumMap<EquipmentSlot, AttachedItemModifiers> restored =
                new EnumMap<>(EquipmentSlot.class);
        if (this.itemModifiers != null) {
            this.itemModifiers.forEach((slot, attached) -> {
                if (attached == null) {
                    return;
                }
                AttachedItemModifiers copy = new AttachedItemModifiers();
                copy.setItemName(attached.getItemName());
                copy.setSlots(new LinkedHashMap<>(attached.getSlots()));
                restored.put(slot, copy);
            });
        }
        player.getInventory().setItemModifiers(restored);
        // Refilled in place rather than replaced, for #bees' reason and `effects` being final: a
        // fresh BssEffectMap would be the same document's map and the player's is the live one.
        player.getEffects().clear();
        BssEffectContainerDocument.toAll(this.effects)
                .forEach(container -> player.getEffects().put(container));
        // THEN the stale-save prune, and it is after the install for the only reason that order
        // works: a container whose window closed while the player was offline must not be in the map
        // at all, and the map has no time filter of its own (BssEffectMap's class comment is the
        // long version). The cache invalidation inside restore() is belt and braces on a fresh
        // player, but it is the documented protocol and this is the documented caller.
        BssEffectService.restore(player, System.currentTimeMillis());
        // THEN the cooldown map, and after restore() so the two do not have to know about each
        // other: an effect that has just been pruned has nothing to do with a structure deadline.
        // Refilled in place for `effects`' reason - the player's map is final and is the live one.
        player.getStructureCooldowns().clear();
        if (this.structureCooldowns != null) {
            this.structureCooldowns.forEach((id, deadline) -> {
                if (id != null && deadline != null) {
                    player.getStructureCooldowns().put(id, deadline);
                }
            });
        }
        // AND THEN the found-bunny set, for structureCooldowns' reason and with the same in-place
        // refill: the player's set is final and is the live one. Cleared first so a document that
        // carries no rows leaves the player with an empty set rather than whatever the constructor
        // had - the same sequence the cooldowns above run.
        player.getCelebrationBunniesFound().clear();
        if (this.celebrationBunniesFound != null) {
            this.celebrationBunniesFound.stream()
                    .filter(Objects::nonNull)
                    .forEach(key -> player.getCelebrationBunniesFound().add(key));
        }
        return player;
    }

}
