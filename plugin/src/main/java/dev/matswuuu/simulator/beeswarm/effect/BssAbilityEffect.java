package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility;
import dev.matswuuu.simulator.beeswarm.ability.mark.Mark;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulReaperAbility;
import dev.matswuuu.simulator.stat.Stat;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Map;

/**
 * A {@link BssStackableEffect} built from one of this project's ported
 * {@link AbstractBoostAbility}s — the four abilities whose buffs were ported as bare numbers with
 * nowhere to go.
 *
 * <p><b>This is the one effect producer that exists in this repository, and it is here because the
 * ability slice said it was waiting for exactly this.</b> {@link AbstractBoostAbility}'s class
 * comment is explicit: <i>"The monolith's {@code StackableEffectContainer} is what made a boost
 * real: it held the buffs, a duration, a stack count and a 'should it be saved' flag […] None of
 * that exists here"</i>, and its {@code maxAmount} field is documented as <i>"not consumed: nothing
 * stacks an effect yet"</i>. This class is that thing, and the four abilities' buffs become real
 * numbers on {@code getStatValue} the moment a caller runs one through it.
 *
 * <p>It lives in {@code effect/} and reads {@code ability/} without writing to it, because
 * {@code ability/} is frozen for this wave — and that is fortunate rather than awkward, because the
 * monolith's answer was to put the effect methods <em>on</em> the ability: in {@code
 * AbstractBoostAbility} were {@code getEffectId() { return name; }},
 * {@code getTexture() { return name; }}, {@code isRestoringDuration() { return true; }} and
 * {@code shouldBeSaved() { return false; }}, with {@code BearMorphAbility} and {@code Mark} each
 * re-declaring a hand-written copy of {@code getContainer()}. All four values are reproduced here
 * from {@link AbstractAbility#getName()} and {@link AbstractBoostAbility}, and the two copies are
 * not reproduced at all.
 *
 * <h2>Every value is the monolith's, and none of it was guessed</h2>
 *
 * <table border="1">
 *   <caption>AbstractBoostAbility → BssAbilityEffect</caption>
 *   <tr><th>monolith</th><th>here</th></tr>
 *   <tr><td>{@code getEffectId() { return name; }}</td><td>{@link #getEffectId()}</td></tr>
 *   <tr><td>{@code getTexture() { return name; }}</td><td>{@link #getTexture()}</td></tr>
 *   <tr><td>{@code isRestoringDuration() { return true; }}</td><td>{@code restoringDuration}</td></tr>
 *   <tr><td>{@code shouldBeSaved() { return false; }}</td><td>{@code shouldBeSaved}</td></tr>
 *   <tr><td>{@code getDuration() * 1000}</td>
 *       <td>{@link #setDurationSeconds(AbstractAbility#getDuration())}</td></tr>
 *   <tr><td>{@code buffs}</td><td>{@link #getBuffs()}, deep-copied</td></tr>
 *   <tr><td>{@code maxAmount}</td><td>{@link #getMaxAmount()}</td></tr>
 * </table>
 *
 * <p>The <b>texture is the ability's name</b>, and that is not decoration: the restoring-duration
 * refresh in {@link BssEffectService} matches on it, so two stacks of the same bear refresh each
 * other and a bear does not refresh a bomb. The monolith's texture was the name too.
 *
 * <p><b>Twenty-two abilities are in reach</b> — five kinds, and the five are the monolith's five
 * boost abilities. {@code BssAbilityEffectTest.everyBuffGrantingAbilityIsReachableAndNothingElseIs}
 * pins all twenty-two names, so the adapter's reach is a fact rather than a claim.
 *
 * <h2>{@code maxAmount} of {@code 0} means "no stacks", and that is the monolith's answer</h2>
 *
 * <p>{@code soul-reaper.yml} declares no {@code maxAmount}, so {@link AbstractBoostAbility}'s
 * {@code int} default of {@code 0} is what {@link #from} hands over. Under the monolith's cap
 * expression {@code maxAmount != -1 && size() >= maxAmount}, a zero cap refuses the very first
 * start — which is the right answer for an ability that declares no stackable bonus at all, and it
 * is preserved rather than "fixed" to unbounded. {@link SoulReaperAbility}'s own class comment
 * records that its buffs are empty too, so the two refusals agree.
 *
 * <h2>The six bunnies' nine buffs are <b>out of reach</b> of this adapter, and it is the class
 * hierarchy rather than a choice</h2>
 *
 * <p>{@link #from} takes an {@link AbstractBoostAbility}, and
 * {@code dev.matswuuu.simulator.beeswarm.ability.easterbunny.EasterBunnyAbility} extends
 * {@link AbstractAbility} — <b>not</b> {@code AbstractBoostAbility}. So it has no {@code buffs()} to
 * read (its nine live in a {@code List<Bunny>}), no {@code maxAmount}, and {@code from} does not
 * accept it.
 *
 * <p>That is the monolith's shape too, and it is worth being exact because the two sides agree for
 * a reason: at {@code e08774ee} the classes that mention {@code StackableEffect} among the abilities
 * are {@code AbstractBoostAbility}, {@code BearMorphAbility} and {@code Mark} — {@code Bomb} and
 * {@code SoulReaperAbility} inherit it. {@code EasterBunnyAbility} is not among them, so a bunny's
 * stat was never inside an {@code EffectContainer} there either, and its
 * {@code buffs()} answering {@link Map#of()} is a reproduction rather than an omission.
 * {@code AbilityCatalogueTest.theBunnyBuffsAreAlsoTheClassTheirStatIs} is the separate sweep that
 * finds the nine in the config; the day they are worth carrying is the day {@link #from} needs a
 * second source, and this is where it goes.
 *
 * <h2>Three deviations, each with a reason</h2>
 *
 * <ul>
 *   <li><b>{@link Mark}'s {@code isTickable() == false} is not carried.</b> The monolith returned
 *       {@code false} so {@code EffectScheduled} would leave the container alone — and
 *       {@code AbilityMarkManager} removed it instead, when the player walked out of the mark's
 *       {@code AxisAlignedBB} or logged off. Neither the bounding box nor the quit hook is ported,
 *       so carrying the override would produce an effect <b>nothing can ever remove</b>: a permanent
 *       {@code POLLEN} buff for the rest of the session. Every effect here is tickable. This is a
 *       deliberate change and the only behavioural divergence from the monolith in this class.</li>
 *   <li><b>{@code localizableName} is absent</b>, as on every other effect — see
 *       {@link BssEffect}'s list.</li>
 *   <li><b>{@code skin}, {@code modelPath}, {@code size} and {@code perLevelDuration} are not
 *       carried.</b> They are the mark's and the bear morph's <em>client and geometry</em>, not
 *       buffs: they ride {@code bss:mark-add} and the morph payload. An effect is a stat grant with
 *       a clock.</li>
 * </ul>
 */
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class BssAbilityEffect extends BssStackableEffect {

    /**
     * The ability this effect was built from, kept so a caller — and a failure message — can name
     * where the numbers came from. Never read by the effect machinery itself.
     */
    private final AbstractBoostAbility ability;

    private BssAbilityEffect(AbstractBoostAbility ability) {
        this.ability = ability;
    }

    /**
     * Builds the effect for {@code ability}.
     *
     * <p>Takes {@link AbstractBoostAbility} rather than {@link AbstractAbility} because that is the
     * type that carries {@code buffs} and {@code maxAmount}, and an ability with neither produces
     * nothing worth starting.
     *
     * <p>The buffs are <b>copied</b> here, by {@link BssEffect#toContainer()} rather than by this
     * method, so an ability definition is never enriched by a player's effect — see
     * {@link BssEffect}'s "Why an effect's buffs are copied into the container rather than shared".
     * This method copies them into the effect's own map only to keep the effect self-contained
     * (it is a {@code GameObject}-free data holder, and its {@link #getBuffs()} has to be a real
     * map rather than a view over a definition's).
     */
    public static BssAbilityEffect from(AbstractBoostAbility ability) {
        BssAbilityEffect effect = new BssAbilityEffect(ability);
        effect.setEffectId(ability.getName());
        effect.setTexture(ability.getName());
        effect.setDurationSeconds(ability.getDuration());
        effect.setMaxAmount(ability.getMaxAmount());
        // Both of these are the monolith's AbstractBoostAbility overrides, and they are the reason
        // an ability effect is not a potion: pressing the button again refreshes the whole stack
        // instead of stacking a second copy, and it does not survive a restart.
        effect.setRestoringDuration(true);
        effect.setShouldBeSaved(false);
        for (Map.Entry<String, Stat> buff : ability.buffs().entrySet()) {
            effect.getBuffs().put(buff.getKey(), buff.getValue().copy());
        }
        return effect;
    }
}