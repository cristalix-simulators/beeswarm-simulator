package dev.matswuuu.simulator.beeswarm.badge;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatProvider;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * The player's earned badge bonuses, as one {@link StatProvider} — the second Beeswarm stat source
 * after the equipped items in
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedStats()}.
 *
 * <h2>Why the monolith's two halves are not here: nothing to apply, and nothing to re-apply</h2>
 *
 * <p>The monolith wrote a badge's bonus into the player's own stat object, in two places that had to
 * agree:
 *
 * <ul>
 *   <li>{@code BadgeService.reward} — on a promotion, {@code merge(-buffValues[ordinal - 1])} then
 *       {@code merge(+buffValues[ordinal])}, i.e. move the total from the old rank's value to the
 *       new one's;</li>
 *   <li>{@code GamePlayerInitializeBadgeListener} — on every login,
 *       {@code merge(+buffValues[ordinal - 1])} for every badge not at {@code JUNIOR}.</li>
 * </ul>
 *
 * <p>The second is not redundant: the monolith's stat map is rebuilt from {@code stats.yml} and the
 * persisted equipment on every login, so the listener was re-establishing a bonus that the first
 * half had applied to an object that no longer existed. Both halves are the cost of storing a
 * derived value.
 *
 * <p>A {@code StatProvider} is derived on every read, so there is no value to write and none to
 * restore: {@link #getStats()} recomputes {@code buffs.get(rank.buffIndex())} for each badge the
 * player has, and a promotion needs no arithmetic at all — the next read sees the new rank. The
 * monolith's off-by-one between the two halves is therefore not reproduced as a behaviour, only
 * preserved as the rule they both agreed on, which is
 * {@link BssBadgeDefinition#getBuffs()}{@code .get(rank.buffIndex())} and nothing at
 * {@code JUNIOR}. {@code BssBadgeWiringTest.theBuffIsTheOneBothMonolithPathsAgreedOn} is that claim.
 *
 * <h2>Why the returned stats are the config's own objects, and why that is safe</h2>
 *
 * <p>{@link #getStats()} hands back the {@link Stat} instances from
 * {@link BssBadgeDefinition#getBuffs()} rather than copies, which is what
 * {@code BeeSwarmPlayerInventory.getEquippedStats()} does and what the platform's own aura and pet
 * providers rely on: {@code SimulatorPlayer.getStatValue} only ever calls
 * {@code providerStat.getValue()} on them. Copying per read would allocate on every stat-screen
 * refresh for no gain.
 *
 * <p>It also means the type is the one the config declared, with no second chance to pick the wrong
 * class — which matters because a wrong class is not an error, it is a bonus that is skipped.
 * {@code BssBadgeWiringTest.everyBadgesBuffMergesIntoItsDeclaredStat} runs the exact
 * {@code canMerge} predicate {@code getStatValue} runs, over all twenty-three badges.
 *
 * <h2>One provider per player, registered once</h2>
 *
 * <p>{@code SimulatorPlayer.statProviders} is a {@code Set} and there is no
 * {@code unregisterStatProvider}, so a provider registered per promotion would accumulate for the
 * life of the player. {@link BssBadgeService#register} registers this one object, once, from
 * {@code SimulatorPlayerInitializer.initializeData} — the same reason
 * {@code BeeSwarmPlayer}'s constructor registers the equipment provider there rather than inside
 * {@code BssEquipment.equip}.
 */
public class BssBadgeStatProvider implements StatProvider {

    private final BeeSwarmPlayer player;

    private final Map<String, BssBadgeDefinition> catalogue;

    public BssBadgeStatProvider(BeeSwarmPlayer player, Map<String, BssBadgeDefinition> catalogue) {
        this.player = player;
        this.catalogue = catalogue;
    }

    /**
     * The bonus each of the player's earned badges currently holds — at most one per badge, and
     * nothing for a badge at {@code JUNIOR} or a badge the config no longer declares.
     *
     * <p>A stored badge naming a badge the shipped file has since dropped contributes nothing rather
     * than throwing. That is the same degradation {@code BeeSwarmPlayerInventory.getEquipped} makes
     * for a slot whose item left the config: the entry survives as an inert name instead of taking
     * the stat screen down for the player who has it.
     */
    @Override
    public Collection<Stat> getStats() {
        List<Stat> stats = new ArrayList<>();
        for (BssBadgeData data : player.getBadges().values()) {
            BssBadgeDefinition definition = catalogue.get(data.getName());
            if (definition == null) {
                continue;
            }
            int index = data.getRank().buffIndex();
            if (index >= 0) {
                stats.add(definition.getBuffs().get(index));
            }
        }
        return stats;
    }

}
