package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.stat.HasStats;
import dev.matswuuu.simulator.stat.Stat;
import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A {@link BssEffect} that is <b>running</b>: a copy of its buffs plus a wall-clock window.
 * The monolith's {@code dev.matswuuu.beeswarm.data.effect.container.EffectContainer}.
 *
 * <h2>Concrete, where the monolith's was too, and there is no subclass registry</h2>
 *
 * <p>The monolith needed Jackson polymorphism here: {@code EffectContainerMixin} carried
 * {@code @JsonTypeInfo} with {@code defaultImpl = EffectContainer.class} and two
 * {@code @JsonSubTypes}, because a stored effect had to come back as the right subtype. That is a
 * third registration to mirror in {@code ConfigResourcesTest.platformConfigMapper()} — the project
 * has been bitten by that mirror drifting from the plugin's mapper at least once — and
 * {@code BssEffectContainerDocument} here avoids the need entirely by carrying
 * {@link #getClassifier()} as an ordinary field and switching on it. So the <b>hierarchy</b> is the
 * monolith's and the <b>polymorphic wire format</b> is not.
 *
 * <h2>The clock is a parameter, never a field</h2>
 *
 * <p>{@link #begin(long)}, {@link #extend(long)} and {@link #isEnded(long)} all take the instant.
 * The monolith's {@code resetTime()} and {@code isEnded()} called {@code System.currentTimeMillis()}
 * from inside the container, which is untestable — a duration can only be proved by sleeping. Here
 * the instant comes from {@link BssEffectService}'s injected {@code LongSupplier}, so a test
 * advances a fake clock and watches a 900-second effect expire. That is the seam, and it is the
 * only reason this class is not simply the monolith's.
 *
 * <p><b>Production passes {@code System::currentTimeMillis} and nothing else does.</b> The clock
 * deliberately does <em>not</em> live on {@link BssEffectMap} or on the player's stat provider:
 * {@link BssEffectStatProvider} must be registerable from
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer}'s constructor, which is reached
 * with nothing but a UUID, and a provider that had to be told what time it is would be one more
 * thing to get wrong at the one place that runs once per player. Time therefore reaches the
 * player's effects through exactly two doors — {@link BssEffectService#expireEnded} and the
 * document read — and both are covered by tests. See {@link BssEffectService} for what that costs.
 *
 * <h2>An un-begun container is ended, which is the safe answer</h2>
 *
 * <p>{@code start} and {@code end} are zero-initialised, so {@link #isEnded(long)} answers
 * {@code true} for a container nobody has begun. A container that escaped {@link #begin(long)}
 * therefore grants nothing and expires on the first tick, rather than granting forever.
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(of = {"id", "effectId", "start", "end"})
public class BssEffectContainer implements HasStats {

    /**
     * The stored discriminator, {@code "default"}. {@link BssStackableEffectContainer} and
     * {@link BssFieldEffectContainer} each declare their own.
     */
    public static final String DEFAULT = "default";

    /**
     * The stored discriminator for {@link BssStackableEffectContainer}.
     */
    public static final String STACKABLE = "stackable";

    /**
     * The stored discriminator for {@link BssFieldEffectContainer}.
     */
    public static final String FIELD = "field";

    /**
     * The per-application identity, and the key inside {@link BssEffectMap}.
     *
     * <p>The monolith's {@code UUID id = UUID.randomUUID()}, kept because a stackable effect can
     * hold several containers for one id and {@link BssEffectMap#stopAll} removes them by container
     * rather than by effect. Final: a container's identity changing after it has been put in a map
     * would orphan it. {@code @EqualsAndHashCode} includes it, which is why two runs of the same
     * effect are two unequal containers — the intended reading of {@code assertEquals} here is
     * "same container", and "same effect" is {@code getEffectId()}.
     */
    private final UUID id = UUID.randomUUID();

    @NotBlank
    private String effectId;

    private String texture = "";

    /**
     * The bonuses that reach {@code getStatValue}, copied from the effect.
     *
     * <p><b>Empty for a {@link BssFieldEffectContainer} and that is not an oversight</b> — see
     * {@link BssFieldEffect}'s class comment. A field effect's stat is read per field by
     * {@link BssEffectMap#fieldBoost(String, String)}.
     */
    private Map<@NotBlank String, Stat> buffs = new LinkedHashMap<>();

    private long durationMillis;

    private boolean restoringDuration;

    private boolean shouldBeSaved = true;

    /**
     * Whether the expiry tick may end this container. {@code true} for everything this slice builds;
     * see {@link BssEffect#isTickable()} and {@link BssAbilityEffect} for the one override the
     * monolith had.
     */
    private boolean tickable = true;

    private int maxAmount = BssEffect.UNBOUNDED;

    /** Wall-clock millis at which this container began. {@code 0} until {@link #begin(long)}. */
    private long start;

    /**
     * Wall-clock millis at which this container ends. {@code 0} until {@link #begin(long)}, which is
     * what makes {@link #isEnded(long)} answer {@code true} for a container nobody began.
     */
    private long end;

    /**
     * The stored discriminator, read by {@link BssEffectContainerDocument#toContainer()} and
     * written by {@link BssEffectContainerDocument#from(BssEffectContainer)}. Not polymorphic — see
     * the class comment for why.
     */
    public String classifier() {
        return DEFAULT;
    }

    @Override
    public Collection<Stat> getStats() {
        return buffs.values();
    }

    /**
     * Every {@link Stat} this container carries, whether or not it reaches {@code getStatValue}.
     *
     * <p>The enrichment question. {@link dev.matswuuu.simulator.stat.StatService#enrich} <b>writes</b>
     * {@code displayName} and {@code textureDisplay}, and {@link dev.matswuuu.simulator.stat.Stat#getWithName()}
     * renders them — an un-enriched stat reads as the literal string {@code "null +800"}. A plain
     * container's {@link #getBuffs()} is the whole of it; {@link BssFieldEffectContainer} adds its
     * {@link BssFieldEffectContainer#getFieldBuffs()}. Both {@link BssEffectService#start} and the
     * per-field reader enrich through this one method, so neither needs an {@code instanceof}.
     *
     * <p>Distinct from {@link #getStats()} on purpose: {@link #getStats()} answers "what does this
     * add to the player's stat", which for a field container is nothing, and conflating the two is
     * how a per-field bonus would silently become a permanent player-wide one.
     */
    public Collection<Stat> allStats() {
        return new ArrayList<>(buffs.values());
    }

    /**
     * Whether this container's stack is uncapped, i.e. {@link #getMaxAmount()} is
     * {@link BssEffect#UNBOUNDED}.
     *
     * <p>Written as a comparison and not as a {@code maxAmount <= 0} test because the monolith's
     * sentinel is exactly {@code -1} and its cap expression was
     * {@code maxAmount != -1 && size() >= maxAmount}. A {@code 0} cap in that expression means "no
     * stacks allowed", which is a real (if useless) answer; treating it as uncapped would not be.
     */
    public boolean isUnbounded() {
        return maxAmount == BssEffect.UNBOUNDED;
    }

    /**
     * Starts the clock: {@code start = now}, {@code end = now + durationMillis}.
     *
     * <p>The monolith's {@code resetTime()}, parameterised. Called by
     * {@link BssEffectService#start} on a freshly built container and <b>not</b> on a restored one,
     * which is the difference between an effect that lasts its duration and one that restarts its
     * duration on every login.
     */
    public void begin(long now) {
        this.start = now;
        this.end = now + durationMillis;
    }

    /**
     * Restarts the window from {@code now} without changing anything else — the monolith's
     * {@code resetTime()} called on an already-running container by the restoring-duration path.
     */
    public void extend(long now) {
        begin(now);
    }

    /**
     * Whether the wall clock has reached {@link #getEnd()}.
     *
     * <p>{@code >=}, so a zero-duration effect is ended the instant it begins, exactly as the
     * monolith's {@code System.currentTimeMillis() >= end} was. The alternative ({@code >}) would
     * make every zero-duration effect immortal, and {@code BssEffect#getDurationSeconds()} allows
     * zero.
     */
    public boolean isEnded(long now) {
        return now >= end;
    }

    /** Milliseconds left, floored at zero. For a HUD this project does not build; for a log line. */
    public long remainingMillis(long now) {
        return Math.max(0L, end - now);
    }
}