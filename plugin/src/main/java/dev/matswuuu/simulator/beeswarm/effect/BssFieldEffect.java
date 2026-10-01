package dev.matswuuu.simulator.beeswarm.effect;

/**
 * A {@link BssStackableEffect} that applies to <b>one field</b>, not to the player. The monolith's
 * {@code dev.matswuuu.beeswarm.data.effect.FieldEffect}, and the reason the monolith had three
 * effect interfaces rather than one.
 *
 * <h2>A field effect grants nothing to {@code getStatValue}, and that is the whole design</h2>
 *
 * <p>The monolith's {@code FieldEffect.getContainer(String field)} built a
 * {@code FieldEffectContainer} and set {@code fieldBuffs} on it — and left {@code buffs} at its
 * {@code Collections.emptyMap()} default. Since {@code EffectContainer.getStats()} returns
 * {@code buffs}, <b>a field effect's stat was never in the player's stat map</b>. It was read from
 * the side, by the collection funnel:
 *
 * <pre>{@code
 *     var fieldBoost = 1 + gamePlayer.getEffects().entrySet(FieldEffectContainer.class).stream()
 *             .filter(c -> ((FieldEffectContainer) c.getValue()).getField().equals(field.getName()))
 *             .mapToDouble(c -> ((FieldEffectContainer) c.getValue()).getFieldBuffs()
 *                     .get(StatName.POLLEN).multipliedValue())
 *             .sum();
 * }</pre>
 *
 * <p>— {@code PollenManager.collectPollen}, at {@code e08774ee}. That is a <b>per-field</b> bonus:
 * a dice rolled onto the strawberry field doubles pollen there and nowhere else, which is why it
 * cannot be a player stat. {@link BssEffectMap#fieldBoost(String, String)} is that expression, and
 * {@link BssFieldEffectService} is {@code FieldEffectManager}.
 *
 * <p><b>What is not consumed yet, and why it is named rather than skipped.</b> The read lives in
 * {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}, whose package is frozen for this wave,
 * and {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}'s own "What is not here" section
 * already names the missing line and points at
 * {@link dev.matswuuu.simulator.beeswarm.utils.CalculationUtil#applyMultipliers} as the seam it
 * returns through. So the number is produced and reachable and unit-tested here; the one frozen
 * line that would apply it is not this slice's to write. A field effect is therefore
 * <b>correctly inert</b> until that line lands, which is a different statement from "does nothing":
 * the container is in the player's map, expires on its own clock, and answers the boost query.
 *
 * <h2>{@link #toContainer()} takes the field, and one effect fills N of them</h2>
 *
 * <p>Not a field on the effect, because a single {@code loaded-dice} rolled three times produces
 * three containers for three <em>different</em> fields from the same definition — the monolith's
 * {@code FieldEffectManager.execute} looped {@code fieldBoostItem.getContainer(field.getName())}
 * over the drawn fields. The {@link BssStackableEffect#UNBOUNDED} cap is therefore inherited
 * unchanged, and so is the monolith's {@code getTexture() { return ""; }}: the container's texture
 * is {@link #textureFor(String)}, which is {@code field + "_field"} and makes the restoring-duration
 * match field-local — refreshing a dice on the sunflower field does not extend the one on the clover.
 *
 * <h2>The {@code effectId} is shared across fields on purpose</h2>
 *
 * <p>All three dice share {@code "dice-boost"} (the monolith's {@code DiceItem} constructor sets it,
 * so {@code field-dice}, {@code smooth-dice} and {@code loaded-dice} are one effect id). So the map
 * is indexed by id and holds one container per field under it, which is exactly what
 * {@link BssFieldEffectService#execute} needs: it stops every container of that id before starting
 * the new ones.
 */
public class BssFieldEffect extends BssStackableEffect {

    /**
     * A container for {@code field}, carrying the buffs as {@link
     * BssFieldEffectContainer#getFieldBuffs()}.
     *
     * <p>{@link BssEffectContainer#getBuffs()} is left empty on purpose — see the class comment.
     * This is the single line that makes a field effect a field effect, and it is asserted by
     * {@link BssFieldEffectServiceTest#aFieldEffectContributesNothingToThePlayersStatValue()}.
     */
    public BssFieldEffectContainer toContainer(String field) {
        BssFieldEffectContainer container = new BssFieldEffectContainer();
        container.setField(field);
        container.setFieldBuffs(copiedBuffs());
        container.setEffectId(getEffectId());
        container.setTexture(textureFor(field));
        container.setDurationMillis(durationMillis());
        container.setRestoringDuration(isRestoringDuration());
        container.setShouldBeSaved(isShouldBeSaved());
        container.setTickable(isTickable());
        container.setMaxAmount(getMaxAmount());
        return container;
    }

    /**
     * {@code field + "_field"}, the monolith's {@code FieldEffect.getContainer}'s
     * {@code .setTexture(field + "_field")}.
     *
     * <p>{@link BssEffect#getTexture()} stays {@code ""} for the definition itself, exactly as the
     * monolith's {@code FieldEffect.getTexture()} returned — and the two are different on purpose,
     * because the field name is not known until the container is built.
     */
    public String textureFor(String field) {
        return field + "_field";
    }
}