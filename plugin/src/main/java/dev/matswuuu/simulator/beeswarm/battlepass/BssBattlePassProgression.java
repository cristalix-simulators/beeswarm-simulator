package dev.matswuuu.simulator.beeswarm.battlepass;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.battlepass.PlayerBattlePassStore;
import dev.matswuuu.simulator.battlepass.config.BattlePassConfig;
import dev.matswuuu.simulator.battlepass.config.BattlePassLevel;
import dev.matswuuu.simulator.player.SimulatorPlayer;

import java.util.List;
import java.util.Objects;

/**
 * The tier roll. The one thing a battle pass does that nothing in simulator-core does.
 *
 * <h2>Why this class exists at all: the platform has no progression spine</h2>
 *
 * <p>Established against the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar
 * (build 972), not against simulator-core's source tree: a scan of every class in it for callers of
 * {@code PlayerBattlePassStore.setXp} finds exactly two, and one of them is
 * {@code PlayerBattlePassStoreDocument}, which is the persistence layer reading a stored value
 * rather than a writer. The only caller that acts is nothing at all. {@code setLevel} has exactly
 * one caller outside that document too, and it is
 * {@code BattlePassPurchaseEventListener.onPlayerBattlePassPurchase}, which adds
 * {@code bundleLevels} when a player BUYS the pass.
 *
 * <p>So on the platform as shipped: {@code xp} is written by nobody, {@code level} only ever jumps
 * when money is spent, and {@code BattlePassQuest.xpReward} - which
 * {@code BattlePassMenu.getQuest} copies into the menu's {@code rewardExp} - is displayed and never
 * granted. A tier cannot advance from progress, because there is no code that turns progress into
 * a tier. That is the gap this class fills, and it is the whole of what this slice ported in Java.
 *
 * <h2>The ladder is read from the supplier, and that is the platform's arithmetic verbatim</h2>
 *
 * <p>{@code BattlePassService} exposes exactly two things this needs:
 * {@code getMaxLevel()} is {@code getLevels().size()} and {@code getLevel(int)} is
 * {@code getLevels().get(level - 1)} - one line each, verified in the resolved jar's bytecode.
 * Both are therefore computed here from the same list the service would read, which removes a
 * dependency the tests could not have honoured anyway: {@code BattlePassService}'s constructor
 * takes an {@code ISocketClient} and an {@code IPlayerDataService} and calls
 * {@code socketClient.registerCapabilities} from its {@code init()}, so merely subclassing it
 * loads {@code ru.cristalix.core.network.CorePackage} and throws {@link NoClassDefFoundError} -
 * and {@code ru.cristalix.core:bukkit-api} may not go on the {@code :plugin} test classpath.
 * {@link BssBattlePassWiringTest#theProgressionReadsTheSameLadderThePlatformsAccessorWould} is the
 * assertion that the two are the same numbers.
 *
 * <h2>What {@code xp} means, and why the loop subtracts</h2>
 *
 * <p>{@code PlayerBattlePassStore.xp} is the progress <em>within</em> the current level, not a
 * running total. {@code BattlePassMenu.getProgress} pairs it with
 * {@code getLevel(level).getRequiredXp()} as {@code maxExperience} and renders
 * {@code experience}/{@code maxExperience} as one bar; a cumulative total against a per-level
 * maximum would show level 5 as a bar of 5000/1000. So earning N xp at level L either fills the
 * bar or rolls it over, and a rollover carries the remainder into the next level rather than
 * discarding it. {@code configs/battlePass.yml} gives all three levels the monolith's
 * {@code requiredExperience: 1000}, so the rollover is currently exact; the loop does not assume
 * that and is correct for a ladder whose rungs differ.
 *
 * <p>Termination is {@code level < levels.size()}, which is the same bound
 * {@code BattlePassService.getMaxLevel()} reports and the same bound {@code BattlePassMenu} renders
 * as {@code maxLevel}, so xp left over at the top level stays in the bar instead of being thrown
 * away or pushed past the maximum.
 *
 * <h2>{@code level} 0 is reachable, and it is not this class's fault</h2>
 *
 * <p>{@code PlayerBattlePassStore}'s constructor seeds {@code level = 1}, but
 * {@code PlayerBattlePassStoreDocument}'s {@code level} field is a bare {@code int} with no
 * initialiser, and {@code to(document)} builds a fresh store and calls {@code setLevel} with it.
 * A player whose document exists but has never stored a level therefore arrives at 0 - and
 * {@code getLevels().get(level - 1)} is {@code get(-1)}, an {@link IndexOutOfBoundsException}
 * thrown from a scheduled task on a live server, which {@code SafeScheduler.guard} would log and
 * swallow once per tick forever. The clamp below is therefore load-bearing rather than defensive,
 * and {@code BssBattlePassWiringTest.aStoredPlayerWithNoLevelDoesNotThrow} is the assertion.
 *
 * <h2>Monotonic, and that is the half of the counting question this class owns</h2>
 *
 * <p>{@code awardXp} only ever adds, and only ever raises the level. A battle pass that gave xp
 * back when a daily window rolled over would be a pass whose completed tiers reopen. The award is
 * triggered on the <em>crossing</em> of a quest's threshold - see
 * {@link BssBattlePassShopProgressListener} - so re-completing a quest in a later period pays
 * again, exactly as the monolith's per-period missions did, while nothing that merely passes time
 * can take anything away. The other half of the question - whether a criterion can read a balance
 * and reopen - is a property of the criterion's requirement type and is asserted in
 * {@code BssBattlePassWiringTest.aResourceBackedCriterionReadsTheBalanceAndReopensOnASpend}.
 *
 * <p>No Bukkit type is touched, so this is unit-testable on its own; it is called from the shop's
 * main-thread purchase path, never from the injected {@code executor}.
 */
public final class BssBattlePassProgression {

    private final ConfigSupplier<BattlePassConfig> config;

    /**
     * @param config the platform's own {@code simulator.battlePass} supplier, reachable from the
     *               composition root as {@code configModule.getBattlePassConfig()}
     */
    public BssBattlePassProgression(ConfigSupplier<BattlePassConfig> config) {
        this.config = Objects.requireNonNull(config, "config");
    }

    /**
     * Credits {@code xpReward} to {@code player} and rolls the tier up as far as that xp reaches.
     *
     * @return how many tiers were gained; 0 both for "the xp was banked in the current level" and
     *         for "nothing was gained", which is why the caller that cares about the crossing reads
     *         the store rather than this return value
     */
    public int awardXp(SimulatorPlayer player, int xpReward) {
        PlayerBattlePassStore store = Objects.requireNonNull(
                player.getBattlePassStore(), "player.getBattlePassStore()");
        List<BattlePassLevel> levels = this.config.get().getLevels();
        if (levels.isEmpty()) {
            // BattlePassLevel.requiredXp is @Positive and BattlePassService.getLevel would already
            // have thrown on an empty ladder, so this is unreachable from a bound config. It is
            // here because the alternative is a while loop over an empty list that reports success
            // while doing nothing, and a silent no-op is the failure mode this project keeps
            // meeting.
            throw new IllegalStateException(
                    "simulator.battlePass binds no levels, so no tier can ever be reached");
        }

        int level = Math.max(1, store.getLevel());
        int xp = store.getXp() + Math.max(0, xpReward);
        int gained = 0;
        // levels.get(level - 1) is BattlePassService.getLevel(level), verbatim.
        while (level < levels.size() && xp >= levels.get(level - 1).getRequiredXp()) {
            xp -= levels.get(level - 1).getRequiredXp();
            level++;
            gained++;
        }

        store.setXp(xp);
        // Unconditionally, and not `if (gained > 0)`: the clamp above is what repairs a stored
        // level of 0, and a player who has that is at most 999 xp from the first rung - so guarding
        // the write on `gained > 0` would leave them at 0 for a hundred purchases while every
        // assertion about the roll said it was fine.
        store.setLevel(level);
        return gained;
    }

    /**
     * {@code BattlePassService.getMaxLevel()}, which is {@code getLevels().size()} and is the same
     * number {@code BattlePassMenu} renders as {@code maxLevel}.
     */
    public int maxLevel() {
        return this.config.get().getLevels().size();
    }
}
