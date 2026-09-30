package dev.matswuuu.simulator.beeswarm.ability;

/**
 * What a bee has to be doing for an ability to be worth flying out for. The monolith's
 * {@code dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility.AbilityType}, verbatim.
 *
 * <p>It is the first half of the selection filter in {@link AbilityService#select}: an ability of
 * the requested type is a candidate, and so is one of {@link #OTHER}, which is how the monolith's
 * three {@code type: OTHER} boosts — {@code focus}, {@code melody} and {@code token-link} — apply
 * wherever the player happens to be.
 *
 * <p><b>Nothing produces one of these yet.</b> The monolith derived it in
 * {@code ServerBeeAbilityHandler.getAbilityType} from {@code User.getTargetMobs()} (a mob system,
 * Wave 3) and {@code FieldService.getField(user)} (a per-player current-field notion that does not
 * exist here), and answered {@code null} when the player was in neither a field nor a fight — in
 * which case no ability was picked and the bee declined. This enum is the vocabulary that
 * derivation will return; it is not the derivation.
 */
public enum AbilityType {

    /**
     * A fight ability — {@code rage}, {@code impale}, {@code shooting-spike} and the three
     * {@code *ATTACK} bear morphs. Only reachable while the player has a target mob.
     */
    ATTACK,

    /**
     * A field ability — everything a bee carries into a flower field. The common case.
     */
    POLLEN,

    /**
     * Always eligible. The monolith used it for a boost with no positional requirement
     * ({@code focus}, {@code melody}) and for {@code token-link}, which is a link between two
     * tokens rather than a thing to fly to.
     */
    OTHER

}