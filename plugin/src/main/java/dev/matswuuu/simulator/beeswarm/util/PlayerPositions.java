package dev.matswuuu.simulator.beeswarm.util;

import java.util.UUID;

/**
 * Where a player is, or {@code null} when they are not there.
 *
 * <p>A seam, for the reason the composition root already owns three of them:
 * {@code dev.matswuuu.simulator.player.SimulatorPlayer#getPlayer()} returns a Bukkit {@code Player}
 * through {@code Bukkit.getPlayer}, which a unit test cannot call, and the platform's
 * {@code SimulatorPlayerService} has no online-player accessor at all. So the composition root is
 * the only place that knows how a player id becomes a position, and a test supplies its own.
 *
 * <p>It is a separate interface from a {@link java.util.function.Function} because {@code null} is
 * a real answer and a bare {@code Function} returning {@code null} is indistinguishable from a
 * mis-wired seam at the call site. {@code null} here means <em>logged out</em>, which both the
 * flame and the bubble sweeps treat as "drop this, pay nothing" — the monolith's
 * {@code GamePlayerUtil.getGamePlayer} returning nothing.
 *
 * <p><b>Main thread only.</b> The composition root's implementation reaches Bukkit, and the only
 * callers are the two sweeps, which are Bukkit repeating tasks.
 *
 * @see PlayerPosition
 */
@FunctionalInterface
public interface PlayerPositions {

    /**
     * @param playerId the id to resolve
     * @return where that player is, or {@code null} when Bukkit cannot name them — a quit that has
     *         not been processed yet, which is a normal race rather than a failure
     */
    PlayerPosition positionOf(UUID playerId);
}
