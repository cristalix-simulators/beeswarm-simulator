package dev.matswuuu.simulator.beeswarm.passive;

import lombok.Getter;

/**
 * The six things a bee species can do by itself or a player can wear. The monolith's
 * {@code dev.matswuuu.beeswarm.data.passive.PassiveAbility}, all six constants and all six in the
 * same declaration order.
 *
 * <h2>The names are a config vocabulary and a persisted one</h2>
 *
 * <p>{@code configs/bee.yml} writes {@code passives: [GATHERING_FLAME]} on {@code fire} and
 * {@code demon}; {@code configs/modifier.yml} writes the same five spellings under its colour table
 * and {@code GATHERING_WALK} on its one declared modifier. Jackson resolves a bare YAML string to
 * the constant of that name, so <b>a rename is a {@code reload()} failure</b> rather than a passive
 * that silently stops activating — which is the whole reason this is an enum and not the
 * {@code List<String>} the two config families carried while this class did not exist. See
 * {@link dev.matswuuu.simulator.beeswarm.bee.BssBeeType#getPassives()} and
 * {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier#getPassives()}, whose
 * javadocs both said what the passive wave would do to them and have now had it done to them.
 *
 * <p>The declaration order is therefore load-bearing for the same reason
 * {@link dev.matswuuu.simulator.beeswarm.item.modifier.ModifierRarity}'s is: it is the order
 * {@link WalkingPassiveService} applies them in, and it is the order both files above list the
 * constants in. Inserting one in the middle changes which of two passives runs first for a player
 * who wears both, which is why the second walk in {@link WalkingPassiveService} iterates
 * {@link #values()} rather than naming them.
 *
 * <h2>What is not here</h2>
 *
 * <p><b>{@code getLocalizedName()}, which was
 * {@code String.format(I18NPattern.PASSIVE_NAME, name())}.</b> This repository has no i18n layer
 * ({@code AGENTS.md}: user-facing strings are hardcoded literals) and the monolith's pattern has no
 * string behind it here, so a localised name would be an invented one rather than a ported one.
 * {@link dev.matswuuu.simulator.beeswarm.item.modifier.ModifierRarity} declined the same call for
 * the same reason and says so; a text pass owns both.
 *
 * <h2>{@link #getDataClass()} has one answer for all six, and that is the monolith's</h2>
 *
 * <p>The monolith declared the per-constant {@code dataClass} field and the no-argument constructor
 * that fills it with {@code PassiveAbilityData.class}, and <b>no constant passed anything else</b>:
 * all six declared their data through the no-arg form. The field and the constructor are kept
 * because they are what the type is for — {@link PassiveAbilityData} is the payload the client HUD
 * draws a cooldown timer from — and because dropping them would mean re-adding them when the first
 * passive with a real data class arrives. It is carried, not used, and that is stated here rather
 * than left for a reader to discover.
 */
@Getter
public enum PassiveAbility {

    /**
     * Collects a soul from a barren flower and spends souls on the soul-ascender chain. The only
     * passive whose {@link PassiveAbilityData#setCount(int)} is written anywhere, and its writer is
     * excluded from this port — see
     * {@link dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityGrants}'s class comment.
     */
    SOUL_ASCENDER,

    /**
     * A bee of a carrying species finishes a gathering trip and may leave a flame behind. Read by
     * {@link dev.matswuuu.simulator.beeswarm.flame.FlameGatherListener} off the <em>bee type</em>,
     * not off the player: this is a property of a bee, not something a player wears.
     */
    GATHERING_FLAME,

    /** The bubble sibling of {@link #GATHERING_FLAME}. */
    GATHERING_BUBBLE,

    /**
     * Walking on a flower gathers from it. A player passive, granted by a modifier.
     */
    GATHERING_WALK,

    /**
     * Walking on a flower freezes it, so it regrows more slowly. A player passive, granted by a
     * modifier.
     *
     * <p><b>The state is written and nothing reads it yet</b>, and the one line that would read it
     * is in the frozen {@code field/} package. See {@link WalkingPassiveService#freeze}.
     */
    FROST_WALK,

    /** Walking on a flower leaves goo on it. A player passive, granted by a modifier. */
    GOO_FOOTSTEP;

    /**
     * The per-passive payload class. The monolith declared this field on the enum and every constant
     * took the no-argument constructor, so all six answers are {@link PassiveAbilityData}. See the
     * class comment.
     */
    private final Class<? extends PassiveAbilityData> dataClass;

    PassiveAbility() {
        this(PassiveAbilityData.class);
    }

    PassiveAbility(Class<? extends PassiveAbilityData> dataClass) {
        this.dataClass = dataClass;
    }

}