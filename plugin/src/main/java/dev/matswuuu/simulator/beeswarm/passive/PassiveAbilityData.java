package dev.matswuuu.simulator.beeswarm.passive;

import lombok.Data;

/**
 * What the client needs to draw one passive: how far along its counter is, and when its cooldown
 * window is. The monolith's {@code dev.matswuuu.beeswarm.data.passive.PassiveAbilityData}, all three
 * fields and their types.
 *
 * <h2>Nothing in this port writes any of the three, and that is the monolith's own state</h2>
 *
 * <p>Verified against {@code e08774ee} rather than assumed. {@code setCount} is called from exactly
 * one place in the whole monolith — {@code FlowerSoulService.addSoul} — and {@code setCooldownStart}
 * and {@code setCooldownEnd} from <b>none</b>; the two cooldown fields are read only by the client's
 * {@code PassiveAbilityElement}, which is UI and is not ported. So a payload built here carries three
 * zeros, and it would have carried three zeros in the monolith too for every passive except the soul.
 *
 * <p>The class is carried rather than dropped, for {@link
 * dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier#getTimeCreated()}'s reason: it is
 * the payload's shape, so a client cannot be written against a different one, and a field that is
 * dropped is a field a later wave cannot recover.
 *
 * <h2>{@code count} is a soul count, and only because nothing else uses the field</h2>
 *
 * <p>The monolith did not name it per passive; {@code SOUL_ASCENDER} was the only reader. Carrying
 * the monolith's name rather than {@code soulCount} keeps the wire format identical, and a second
 * passive that wants a counter reuses this one — which is what the monolith's
 * {@code PassiveAbilityData} base class was for.
 *
 * <h2>It is a mutable bean because Jackson has to construct it reflectively</h2>
 *
 * <p>It travels inside {@link PassiveAbilityUpdatePayload} as a map <em>value</em>, so it is
 * deserialised rather than constructed, and an immutable record with one canonical constructor would
 * not survive the round trip the way {@link
 * dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry} could not. {@code @Data} generates
 * the no-argument constructor that needs.
 */
@Data
public class PassiveAbilityData {

    /** The monolith's {@code int count}, read only by {@code FlowerSoulService}. See the class comment. */
    private int count;

    /** The monolith's {@code long cooldownStart}: never written anywhere in the monolith. */
    private long cooldownStart;

    /** The monolith's {@code long cooldownEnd}: never written anywhere in the monolith. */
    private long cooldownEnd;

}