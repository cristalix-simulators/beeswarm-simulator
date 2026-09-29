package dev.matswuuu.simulator.beeswarm.user;

import java.util.EnumMap;
import java.util.Map;

/**
 * What one {@link PollenManager#collectPollen} call produced: honey, pollen, and where it came from.
 *
 * <p>Verbatim from the monolith's {@code dev.matswuuu.beeswarm.user.CollectedPollenData}, which
 * was a record with the same four components and the same two metadata helpers. It exists so a
 * caller can act on the outcome without re-deriving it — the monolith's void-returning overload
 * threw the numbers away and the {@code BEE_ABILITY} bulk path had to accumulate them by hand.
 *
 * <h2>The empty result is not the same as collecting nothing</h2>
 *
 * <p>{@link #CollectedPollenData()} is the rejection result: no honey, no pollen, and a
 * <b>{@code null} {@link #source()}}</b>. Every one of {@link PollenManager}'s early exits returns
 * it. That is what {@code ServerBeeGatherHandler}'s {@code pollenData.source() != null} check was
 * reading, and it is the reason {@link #source()} is {@code null} rather than defaulted — an empty
 * result and a successful collection that happened to pay nothing are different facts, and the
 * monolith's check could only tell them apart through this field.
 *
 * <h2>Metadata is writable on every instance, unlike the monolith's</h2>
 *
 * <p>The monolith's no-argument constructor passed {@code Collections.emptyMap()}, so
 * {@link #setMetadata} on a rejection result would have thrown
 * {@link UnsupportedOperationException}. Nothing reached it — the only caller of
 * {@code setMetadata} built its own three-argument instance, which used an {@link EnumMap} — but
 * the pair was a trap rather than a contract. Both constructors allocate a mutable {@code EnumMap}
 * here. Nothing that read the metadata map can tell the difference.
 *
 * <p>The keys themselves are the monolith's. {@link MetadataKey#BEE} and
 * {@link MetadataKey#BEE_ABILITY} were set only by the bulk
 * {@code collectPollen(Collection<FlowerBlock>, ...)} overload, which needs the {@code Bee} and
 * {@code AbstractAbility} types that Wave 1 has not ported; see {@link PollenManager}. The keys
 * stay because the values they will hold do.
 */
public record CollectedPollenData(double honey,
                                  double pollen,
                                  PollenSource source,
                                  Map<MetadataKey, Object> metadata) {

    public CollectedPollenData(double honey, double pollen, PollenSource source) {
        this(honey, pollen, source, new EnumMap<>(MetadataKey.class));
    }

    /** The rejection result — nothing collected, and no source. See the class comment. */
    public CollectedPollenData() {
        this(0, 0, null, new EnumMap<>(MetadataKey.class));
    }

    public void setMetadata(MetadataKey key, Object value) {
        this.metadata.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getMetadata(MetadataKey key) {
        return (T) this.metadata.get(key);
    }

    public enum MetadataKey {
        BEE,
        BEE_ABILITY
    }

}
