package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * The production amount, until the bee types exist.
 *
 * <h2>Why this is a class and not a lambda at the construction site</h2>
 *
 * <p>Because a {@code (player, index) -> 0} lambda is indistinguishable from a deliberate balance
 * decision, and its effect is that the hive spins the full 720° per bee and pays <b>nothing, ever,
 * with nothing logged</b> — the most expensive-looking path in the game silently doing no work. A
 * named class carrying a named failure is not that.
 *
 * <h2>Why it throws rather than returning a placeholder number</h2>
 *
 * <p>The monolith's value is {@code beeType.getProductionAmount()} scaled by level: an ordinary bee
 * carried 20, a legendary diamond bee 250. Any number invented here would be a balance decision
 * made in a tick-loop task, and {@link dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource}
 * says the wave that ports the bee types supplies the real numbers and that nothing in
 * {@code PollenConversionService} changes when it does.
 *
 * <p><b>The path is unreachable today</b>, and that is structural rather than hopeful.
 * {@code BeeProductionSource} is called from exactly one place, {@code ServerBeeHiveHandler.makeHoney},
 * which {@code BeeHiveHandler.handle} reaches only after a full 720° spin, which requires the player
 * to be in {@code convertingBeeMap}, which only {@code setConverting(playerId, true)} puts there —
 * and nothing in the tree calls that. The caller that eventually will is the unbuilt
 * {@code HiveManager}, whose constructor has to pass a real source for this class to be replaced at
 * all. {@code ServerBeeHiveHandlerTest} is the test that would fail first if that changed.
 */
public class UnportedBeeProduction implements BeeProductionSource {

    @Override
    public double productionAmount(BeeSwarmPlayer player, int beeIndex) {
        throw new UnsupportedOperationException(
                "Bee production amounts come from beeType.yml, which is not ported. Bees in that "
                        + "config carry 20 to 250 depending on type, so there is no defensible "
                        + "placeholder: 0 would make the hive spin and pay nothing forever without "
                        + "logging, and any other number is a balance decision made in a tick-loop "
                        + "task. Replace this with a source reading the bee type config.");
    }

}
