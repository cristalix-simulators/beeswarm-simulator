package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.persistent.StatDocument;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The stored form of one {@link BssEffectContainer}. The monolith's Jackson mixin
 * ({@code EffectContainerMixin}) and the {@code @JsonTypeInfo}/{@code @JsonSubTypes} pair on
 * {@code EffectContainer}, replaced by a field.
 *
 * <h2>Why a discriminator field and not polymorphic Jackson</h2>
 *
 * <p>The monolith's {@code EffectContainer} carried
 * {@code @JsonTypeInfo(use = Id.NAME, property = "type", defaultImpl = EffectContainer.class)} and two
 * {@code @JsonSubTypes}, which meant a stored effect was read back through Jackson's own type
 * resolution. On this platform that is a third registration to keep in step: the plugin's
 * {@code ObjectMapper} is built in {@code BeeSwarmSimulatorPlugin} and
 * {@code ConfigResourcesTest.platformConfigMapper()} is a hand-kept mirror of it, and that mirror
 * has already drifted once (the {@code RewardMixin} comment in {@code ConfigResourcesTest} records
 * it). {@link #type} is an ordinary field and {@link #toContainer()} is an ordinary switch, so
 * adding the third effect-container kind later touches no mapper at all.
 *
 * <p>The <b>subtype hierarchy is still the monolith's</b> — {@link BssStackableEffectContainer} then
 * {@link BssFieldEffectContainer} — because {@code instanceof} is a load-bearing question
 * ({@link BssEffectMap#ofType}) and the classifier only answers it after a read.
 *
 * <h2>Stats go through {@link StatDocument}, so the platform's own persistence is reused</h2>
 *
 * <p>{@link StatDocument} is abstract and carries its own
 * {@code @JsonTypeInfo(use = Id.NAME, property = "type")} with a {@code REGISTRY} for
 * {@link FlatStat} and {@link PercentStat}. That is already registered in both mappers — it is how
 * {@code BssStatItemModifierDocument} stores its rolled stats — so writing a {@code Map<String,
 * Stat>} here means {@code StatDocument.from}/{@code StatDocument.to} and nothing else. Hand-rolling
 * a stat's own shape would have been a fourth place for {@code Stat} to be described.
 *
 * <p><b>Which means a stat this platform can hold but {@code StatDocument} cannot is a hard
 * error.</b> A {@link Stat} subclass with no entry in {@code Stat.REGISTRY} and no
 * {@code StatDocument} beside it is one: {@code StatDocument.from} throws. No ported effect grants
 * such a stat — every ability buff is a {@code FlatStat} or a {@code PercentStat}, asserted by
 * {@code AbilityCatalogueTest} — but a future effect that did would fail loudly on the first save
 * rather than quietly storing nothing. That pairing is the rule: a {@code Stat} and its
 * {@code StatDocument} land together or neither lands, and {@code StatRegistrationTest} enforces
 * the half of it that can be enforced from here.
 *
 * <h2>Why a flat {@code List} of documents and not the monolith's nested map</h2>
 *
 * <p>The monolith persisted {@code Map<String, Map<UUID, EffectContainer>>}, which stores the effect
 * id and the container id twice — once as the key, once inside the container. A list carries both on
 * the row and {@link BssEffectMap}'s constructor rebuilds the map from it, so the two representations
 * cannot disagree. See {@link BssEffectMap}'s constructor for why seeding both halves from it is
 * safe.
 */
@Data
public class BssEffectContainerDocument {

    /**
     * {@link BssEffectContainer#DEFAULT}, {@link BssEffectContainer#STACKABLE} or
     * {@link BssEffectContainer#FIELD}.
     *
     * <p>Defaults to {@code "default"} rather than null because that is the answer for an absent
     * key, and {@link #toContainer()} switch on {@code null} would throw on a hand-written or
     * truncated document where "plain effect" is the only sensible reading.
     */
    @NotBlank
    private String type = BssEffectContainer.DEFAULT;

    private UUID id;

    @NotBlank
    private String effectId;

    private String texture = "";

    /**
     * Nullable, and {@link #toContainer()} coerces a null to an empty map: a stored
     * {@code {"buffs": null}} calls the setter with {@code null} rather than leaving the key absent,
     * and a null map here would be an NPE inside {@code getStatValue}.
     */
    private Map<@NotBlank String, StatDocument<?>> buffs = new LinkedHashMap<>();

    private int maxAmount = BssEffect.UNBOUNDED;

    private long durationMillis;

    private boolean restoringDuration;

    private boolean shouldBeSaved;

    private boolean tickable = true;

    private long start;

    private long end;

    /**
     * {@link BssFieldEffectContainer#getField()} only. {@code null} on the other two classifiers,
     * which is why {@link #toContainer()} ignores it unless {@link #type} is {@code "field"}.
     */
    private String field;

    /** {@link BssFieldEffectContainer#getFieldBuffs()} only. See {@link #field}. */
    private Map<@NotBlank String, StatDocument<?>> fieldBuffs;

    /**
     * A document for {@code container}, carrying copies of its stats as {@link StatDocument}s.
     *
     * <p>The <b>wall-clock window</b> ({@link #start}, {@link #end}) is written, and that is the
     * point of persisting an effect at all: a 1200-second super-smoothie has to come back with the
     * 600 seconds it had left, not with a fresh 1200 and not with none. {@code BssEffectMap's}
     * constructor does not restart it; see that class.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static BssEffectContainerDocument from(BssEffectContainer container) {
        BssEffectContainerDocument document = new BssEffectContainerDocument();
        document.setType(container.classifier());
        document.setId(container.getId());
        document.setEffectId(container.getEffectId());
        document.setTexture(container.getTexture());
        document.setBuffs(statDocuments(container.getBuffs()));
        document.setMaxAmount(container.getMaxAmount());
        document.setDurationMillis(container.getDurationMillis());
        document.setRestoringDuration(container.isRestoringDuration());
        document.setShouldBeSaved(container.isShouldBeSaved());
        document.setTickable(container.isTickable());
        document.setStart(container.getStart());
        document.setEnd(container.getEnd());
        if (container instanceof BssFieldEffectContainer fieldContainer) {
            document.setField(fieldContainer.getField());
            document.setFieldBuffs(statDocuments(fieldContainer.getFieldBuffs()));
        }
        return document;
    }

    /**
     * The container this document describes.
     *
     * <p>An unrecognised {@link #type} yields a plain {@link BssEffectContainer} rather than a
     * throw. That is the same degradation {@code BeeSwarmPlayerInventory.getEquipped} makes for a
     * slot whose item left the config: a stored row from a build that had a fifth kind comes back
     * as the closest thing this build has, with its buffs intact, rather than taking the player's
     * first login down.
     */
    public BssEffectContainer toContainer() {
        BssEffectContainer container = switch (type == null ? BssEffectContainer.DEFAULT : type) {
            case BssEffectContainer.FIELD -> new BssFieldEffectContainer();
            case BssEffectContainer.STACKABLE -> new BssStackableEffectContainer();
            default -> new BssEffectContainer();
        };
        container.setEffectId(effectId);
        container.setTexture(texture == null ? "" : texture);
        container.setBuffs(stats(buffs));
        container.setMaxAmount(maxAmount);
        container.setDurationMillis(durationMillis);
        container.setRestoringDuration(restoringDuration);
        container.setShouldBeSaved(shouldBeSaved);
        container.setTickable(tickable);
        container.setStart(start);
        container.setEnd(end);
        if (container instanceof BssFieldEffectContainer fieldContainer) {
            fieldContainer.setField(field);
            fieldContainer.setFieldBuffs(stats(fieldBuffs));
        }
        return container;
    }

    /**
     * Every container this document describes is one row; the list form is what
     * {@link dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument} holds.
     */
    public static List<BssEffectContainerDocument> fromAll(
            Collection<BssEffectContainer> containers) {
        return containers.stream().map(BssEffectContainerDocument::from).toList();
    }

    /** The inverse of {@link #fromAll}, skipping a null list rather than throwing. */
    public static List<BssEffectContainer> toAll(List<BssEffectContainerDocument> documents) {
        if (documents == null) {
            return List.of();
        }
        return documents.stream()
                .filter(document -> document != null && document.getEffectId() != null)
                .map(BssEffectContainerDocument::toContainer)
                .toList();
    }

    /** Only {@link FlatStat} and {@link PercentStat} survive; see the class comment. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Map<String, StatDocument<?>> statDocuments(Map<String, Stat> stats) {
        Map<String, StatDocument<?>> documents = new LinkedHashMap<>();
        stats.forEach((name, stat) -> {
            if (stat != null) {
                documents.put(name, (StatDocument<?>) (StatDocument) StatDocument.from(stat));
            }
        });
        return documents;
    }

    private static Map<String, Stat> stats(Map<String, StatDocument<?>> documents) {
        Map<String, Stat> stats = new LinkedHashMap<>();
        if (documents != null) {
            documents.forEach((name, document) -> {
                if (document != null) {
                    stats.put(name, StatDocument.to(document));
                }
            });
        }
        return stats;
    }
}