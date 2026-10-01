package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.stat.HasStats;
import dev.matswuuu.simulator.stat.Stat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A timed bundle of stat bonuses: the monolith's {@code dev.matswuuu.beeswarm.data.effect.Effect},
 * and the seam {@code dev.matswuuu.simulator.stat.StatHolder} never had.
 *
 * <h2>This is a genuine port, and the platform offered nothing</h2>
 *
 * <p>Before this slice {@code simulator-core} had no effect system at all. Its only two files
 * matching {@code effect} are {@code event/booster/config/EffectBoosterRewardDefinition} and
 * {@code event/booster/handler/EffectBoosterHandler}, and both are about Bukkit's
 * {@code org.bukkit.potion.PotionEffect} — a vanilla potion granted by a purchased arena booster,
 * which is a different concept under a similar name. There is no {@code Effect}, no
 * {@code StatProvider} for timed bonuses and no expiry anywhere in the platform's jar, so nothing
 * here is a rename.
 *
 * <p>What the platform <em>does</em> have is the other half and it is enough: {@link HasStats} and
 * {@code SimulatorPlayer.registerStatProvider}. An effect on this platform is therefore
 * <b>a {@code StatProvider} with a clock</b>, and the whole of {@link BssEffectService} is that
 * idea plus the bookkeeping around when the provider stops contributing. See
 * {@link BssEffectStatProvider} for why the provider is registered once per player rather than per
 * effect, and {@link BssEffectContainer} for what the monolith's {@code EffectContainer} held.
 *
 * <h2>Why an effect's buffs are copied into the container rather than shared</h2>
 *
 * <p>The monolith's {@code Effect.getStats()} returned the effect's own live map, and the
 * container was a different object handed the same {@code Map<String, Stat>}. On this platform
 * that would be worse than a no-op, because {@link dev.matswuuu.simulator.stat.StatService#enrich}
 * <b>writes</b> {@code displayName} and {@code textureDisplay} onto the stats it is given, and the
 * provider hands those very objects to {@code getStatValue} on every cache miss. A shared map
 * would mean one player's effect enriching the ability definition that every other player reads
 * from — and a document snapshot that aliases a live {@code Stat}. So {@link #toContainer()} takes
 * a {@link Stat#copy()} of every buff, and the container owns them.
 *
 * <p>The consequence worth stating: a container is a <b>snapshot</b>. Changing
 * {@code ability.yml} and reloading retunes the next effect a player starts, not one already
 * running. That is the same policy {@link dev.matswuuu.simulator.beeswarm.player.persistence.
 * BeeSwarmPlayerDocument} applies to badges and modifiers, and for the same reason.
 *
 * <h2>Four fields of the monolith's {@code Effect} are not here, each for a reason</h2>
 *
 * <ul>
 *   <li><b>{@code localizedName}.</b> Its only reader was the client HUD's effect widget
 *       ({@code mod-ui/hud/effect/}), which this project does not port — the {@code mod} module is a
 *       twelve-line entrypoint. This project has no i18n layer either, and the monolith's value was
 *       itself a wrapper around the name ({@code I18NPattern.ITEM_LOCALIZED_NAME_PATTERN
 *       .formatted(name)}). A second place for a name that is already the effect's id is the
 *       thing {@link dev.matswuuu.simulator.beeswarm.item.BssItem} warns about.</li>
 *   <li><b>{@code isTickable()}.</b> It is a field on {@link BssEffectContainer} instead, because
 *       it is a property of the <em>runtime</em> container rather than of the definition, and the
 *       one ability that overrode it ({@code Mark}, in the monolith) is overridden here by the
 *       adapter — see {@link BssAbilityEffect} for why the override is deliberately not carried.</li>
 *   <li><b>{@code getStats()} vs {@code getBuffs()}.</b> The monolith declared both and made
 *       {@code getStats()} a default that delegated to {@code getBuffs()}, marked
 *       {@code // TODO: Remove}. {@link HasStats#getStats()} is this platform's name for the same
 *       thing and is implemented once.</li>
 *   <li><b>The {@code Stative} base and {@code TypableObject}.</b> {@code Stative} was the monolith's
 *       stat-holder interface, superseded by {@link HasStats}; {@code TypableObject} drove the
 *       static {@code TYPE_MAP} string registry that {@code BssItem}'s own javadoc already
 *       attributes to {@code GameObject.REGISTRY} plus {@code GameObjectService}. Effects are not
 *       game objects and are never looked up by a config type string.</li>
 * </ul>
 *
 * <h2>{@link #getDurationSeconds()} is named for its unit on purpose</h2>
 *
 * <p>The monolith's field was {@code double duration} and every {@code getContainer()} multiplied
 * it by 1000 in the same expression that built the container, so the unit lived in four copies of
 * {@code .setDuration(getDuration() * 1000)}. The unit is seconds in every file that declares one —
 * {@code boostItem.yml}'s {@code 30}/{@code 600}/{@code 900}/{@code 1200}, {@code diceItem.yml}'s
 * {@code 900}, {@code glitter.yml}'s {@code 600} — and {@link
 * dev.matswuuu.simulator.beeswarm.ability.AbstractAbility#getDuration()} is seconds too, which is
 * why {@link BssAbilityEffect} can hand its value straight across. The name carries the unit so the
 * conversion happens exactly once, in {@link #durationMillis()}.
 *
 * <p>It is <em>not</em> uniform across the monolith, and that is preserved rather than fixed: two
 * abilities declare {@code duration: 10000} where the unit is plainly milliseconds, and
 * {@code Mark} carries {@code perLevelDuration} in milliseconds beside a {@code duration} in
 * seconds. See {@link
 * dev.matswuuu.simulator.beeswarm.ability.AbstractAbility#getDuration()}, which records it.
 *
 * @see BssStackableEffect
 * @see BssFieldEffect
 * @see BssEffectContainer
 */
@Data
public abstract class BssEffect implements HasStats {

    /**
     * {@code -1}, and the monolith's {@code FieldEffect.getMaxAmount()} answer for "no cap".
     *
     * <p>It lives on the base rather than on {@link BssStackableEffect} because a plain effect was
     * <em>never capped</em> in the monolith either: {@code EffectContainer} had no {@code maxAmount}
     * field at all, and {@code EffectService}'s only cap test was
     * {@code maxAmount != -1 && effects.size() >= maxAmount} on the stackable path. One sentinel on
     * the base reproduces both halves, and {@link BssEffectContainer#isUnbounded()} reads it.
     */
    public static final int UNBOUNDED = -1;

    /**
     * The catalogue key, and the key a player's effect map is indexed by.
     *
     * <p>{@code @NotBlank} because a blank id would key a map on the empty string and silently
     * collide with every other blank id; the annotation makes it a config-binding failure rather
     * than a runtime one.
     */
    @NotBlank
    private String effectId;

    /**
     * The icon key, and — this is why it is not decoration — <b>the identity two same-kind effects
     * are matched on when one refreshes the other</b>. The monolith's
     * {@code EffectService.getSimilarContainers(user, texture)} filtered the player's containers by
     * {@code container.getTexture().equals(texture)} and reset them all when a restoring-duration
     * effect started. Dropping the field would turn "using the booster again extends the whole
     * stack" into "each press starts an independent effect".
     *
     * <p>The empty string is a legal value and is what {@link BssFieldEffect} leaves behind: a field
     * effect's container takes {@code field + "_field"} instead, so that two fields' boosts of the
     * same ability refresh each other separately rather than all at once.
     */
    private String texture = "";

    /**
     * The bonuses, keyed by stat name — the monolith's {@code buffs}, which was a
     * {@code Map<String, Stat>} in {@code StatBoosterItem}, {@code FieldBoostItem},
     * {@code BeanEffect} and {@code AbstractBoostAbility} alike.
     *
     * <p>Insertion-ordered so a stat screen listing an effect's bonuses is stable, and
     * {@code LinkedHashMap} rather than {@code Map.of()} because {@link #setBuffs(Map)} has to be
     * able to accept whatever a definition holds.
     *
     * <p><b>Not null, ever</b>, unlike the monolith's Lombok-generated field which defaulted to
     * {@code null} and was only made non-null because every constructor happened to set it. A null
     * here would be an NPE inside {@code getStatValue} on the tick.
     */
    private Map<@NotBlank String, Stat> buffs = new LinkedHashMap<>();

    /**
     * How long the effect lasts, in <b>seconds</b>. See the class comment.
     *
     * <p>Zero is legal and means "an effect with no duration": it is granted and it ends on the
     * next expiry tick. The monolith had no such value in any of its five effect-bearing configs,
     * so nothing here depends on what zero means.
     */
    private double durationSeconds;

    /**
     * The stack cap, or {@link #UNBOUNDED}. See that constant for why it is on the base.
     */
    private int maxAmount = UNBOUNDED;

    /**
     * Whether starting this effect <b>refreshes the ones already running</b>.
     *
     * <p>The monolith's {@code Effect.isRestoringDuration()}, default {@code false} and overridden
     * to {@code true} by {@code AbstractBoostAbility} alone — so of its six effect producers only
     * the ability buffs refreshed, and {@link BssAbilityEffect} keeps that answer rather than
     * generalising it.
     */
    private boolean restoringDuration;

    /**
     * Whether the effect survives a restart.
     *
     * <p>The monolith's {@code Effect.shouldBeSaved()}, default {@code true} and overridden to
     * {@code false} by {@code AbstractBoostAbility}. It is honoured by {@link BssEffectMap}, which
     * keeps a persisted subset, and read by
     * {@link dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument}. The only
     * effects in the monolith that defaulted to {@code true} are the nine stat boosters and the
     * jelly beans — and see {@code BssEffectService}'s class comment for why none of them has a
     * producer in this repository yet.
     */
    private boolean shouldBeSaved = true;

    @Override
    public Collection<Stat> getStats() {
        return buffs.values();
    }

    /**
     * The duration in <b>milliseconds</b>, the unit every container counts in.
     *
     * <p>The monolith's {@code getDuration() * 1000}, written once here instead of at each of the
     * four {@code getContainer()} call sites that each had their own copy. {@link Math#round} rather
     * than a cast so {@code 0.5} seconds is 500 ms and not 0.
     */
    public long durationMillis() {
        return Math.round(durationSeconds * 1000.0);
    }

    /**
     * A fresh container carrying a <b>copy</b> of every buff. The caller is responsible for
     * {@link BssEffectContainer#begin(long)} — {@link BssEffectService#start} does it — so that a
     * container restored from a document keeps the end time it had.
     */
    public BssEffectContainer toContainer() {
        BssEffectContainer container = new BssEffectContainer();
        container.setEffectId(getEffectId());
        container.setTexture(getTexture());
        container.setBuffs(copiedBuffs());
        container.setDurationMillis(durationMillis());
        container.setRestoringDuration(isRestoringDuration());
        container.setShouldBeSaved(isShouldBeSaved());
        container.setTickable(isTickable());
        container.setMaxAmount(getMaxAmount());
        return container;
    }

    /**
     * Whether a container built from this effect should be expired by the tick at all.
     *
     * <p>{@code true} for everything here. The monolith overrode it to {@code false} on
     * {@code Mark}, whose container was instead removed by {@code AbilityMarkManager} when the
     * player walked out of the mark's bounding box or logged off. See {@link BssAbilityEffect} for
     * why that override is not carried.
     */
    public boolean isTickable() {
        return true;
    }

    /**
     * {@link Stat#copy()} of every buff, keyed the same way.
     *
     * <p>{@link Stat#copy()} rather than the instance because the container <b>owns</b> its stats:
     * {@link dev.matswuuu.simulator.stat.StatService#enrich} writes onto them, and the provider
     * hands them to {@code getStatValue}. A shared {@code Stat} would be enriched by the first
     * player to start the effect and read by everybody after.
     */
    protected Map<String, Stat> copiedBuffs() {
        Map<String, Stat> copies = new LinkedHashMap<>();
        buffs.forEach((name, stat) -> copies.put(name, stat == null ? null : stat.copy()));
        return copies;
    }
}