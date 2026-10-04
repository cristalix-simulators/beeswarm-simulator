package dev.matswuuu.simulator.beeswarm.effect;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatProvider;

import java.util.Collection;

/**
 * A player's running effects as one {@link dev.matswuuu.simulator.stat.StatProvider}.
 *
 * <h2>Registered exactly once, in {@link BeeSwarmPlayer}'s constructor</h2>
 *
 * <p>{@code SimulatorPlayer.statProviders} is a {@code Set<StatProvider>} and there is
 * <b>no {@code unregisterStatProvider}</b> — verified against the resolved
 * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar (build
 * {@code 20261001.214404-998}) with {@code javap -p}, whose {@code SimulatorPlayer} declares
 * {@code registerStatProvider}, {@code invalidateStatCache()} and
 * {@code invalidateStatCache(Collection)} and nothing that undoes the registration.
 *
 * <p>So a provider registered per effect would accumulate one per effect for the life of the
 * player: a slow leak, a set that grows without bound, and — worse — a stat read whose cost grows
 * with every potion ever drunk. That is the reason the provider lives in the constructor and reads
 * the player's map <b>lazily</b> on every call, and it is the same arrangement
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedStats()} and
 * {@link dev.matswuuu.simulator.beeswarm.item.BssEquipment} arrived at independently.
 *
 * <p>What this class does <em>not</em> do is invalidate anything. The provider is read on a
 * {@code getStatValue} cache miss, and a miss is only ever going to happen after somebody has
 * dropped the cache — which is {@link BssEffectService}'s job, on every add and every removal.
 * See {@link BssEffectService}'s class comment for why that cannot live here.
 *
 * <h2>What it hands back, and why it is not copies</h2>
 *
 * <p>The containers' own {@link Stat} instances, for
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedStats()}'s
 * reason: {@code SimulatorPlayer.getStatValue} only ever calls
 * {@code providerStat.getValue()} on them, and copying per read would allocate on every stat-screen
 * refresh for no gain. The instances are already private to the containers — {@link BssEffect}'s
 * {@code toContainer()} copies them — so nothing shared is exposed.
 *
 * <p>It is also worth naming what is <b>absent</b>: a {@link BssFieldEffectContainer} adds nothing
 * here, because its {@link BssEffectContainer#getBuffs()} is empty. A field effect is scoped to a
 * field, not to a player. See {@link BssFieldEffect}.
 */
public class BssEffectStatProvider implements StatProvider {

    private final BeeSwarmPlayer player;

    public BssEffectStatProvider(BeeSwarmPlayer player) {
        this.player = player;
    }

    @Override
    public Collection<Stat> getStats() {
        return player.getEffects().activeStats();
    }
}