package dev.matswuuu.simulator.beeswarm.buff;

import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.stat.Stat;
import net.minecraft.server.v1_12_R1.MinecraftServer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Timed stat buffs of online players, fed to their stats through one {@code StatProvider} each.
 *
 * <p>A buff is known by name. Applying a buff the player already has adds a stack, up to its max
 * stacks, and restarts its duration; its stats are the stats of one stack times the stacks. When a
 * buff ends, its stats are recalculated. Buffs are runtime only and are dropped when the player
 * leaves.
 */
public class BuffService {

    public static final long TICKS_INTERVAL = 5;

    private static final long MILLIS_PER_TICK = 50;

    /**
     * key = player id
     */
    private final Map<UUID, PlayerBuffs> players = new HashMap<>();

    /**
     * Feeds the player's buffs to their stats. Call once per player instance, as stat providers
     * cannot be unregistered.
     */
    public void registerStatProvider(SimulatorPlayer simulatorPlayer) {
        UUID playerId = simulatorPlayer.getId();
        simulatorPlayer.registerStatProvider(() -> getStats(playerId));
    }

    private Collection<Stat> getStats(UUID playerId) {
        PlayerBuffs playerBuffs = players.get(playerId);
        if (playerBuffs == null) return Collections.emptyList();

        List<Stat> stats = new ArrayList<>();
        for (ActiveBuff buff : playerBuffs.buffs().values()) {
            stats.addAll(buff.stats);
        }
        return stats;
    }

    /**
     * Gives the player the buff, or adds a stack to the one they have and
     * restarts its duration.
     *
     * @param stackStats the stats one stack gives, which must be registered on
     *                   the player
     * @param maxStacks  the most stacks the buff reaches, at least {@code 1}
     */
    public void apply(SimulatorPlayer simulatorPlayer,
                      String name,
                      Collection<Stat> stackStats,
                      Duration duration,
                      int maxStacks) {
        PlayerBuffs playerBuffs = players.computeIfAbsent(simulatorPlayer.getId(),
                _ -> new PlayerBuffs(simulatorPlayer, new HashMap<>()));
        ActiveBuff buff = playerBuffs.buffs().get(name);

        int stacks;
        if (buff == null) {
            stacks = 1;
            buff = new ActiveBuff();
            playerBuffs.buffs().put(name, buff);
        } else {
            // The stats of a buff applied anew may differ after a config reload.
            stacks = Math.clamp(maxStacks, 1, buff.stacks + 1);
        }

        buff.stacks = stacks;
        buff.expireTick = afterTicks(MinecraftServer.currentTick, duration);
        buff.stats = stackStats.stream()
                .map(stat -> {
                    Stat copy = stat.copy();
                    copy.setValue(stat.getValue() * stacks);
                    return copy;
                })
                .toList();

        simulatorPlayer.invalidateStatCache();
    }

    /**
     * Ends the buffs whose duration ran out and recalculates their stats.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        Iterator<PlayerBuffs> playerIterator = players.values().iterator();
        while (playerIterator.hasNext()) {
            PlayerBuffs playerBuffs = playerIterator.next();
            Iterator<ActiveBuff> buffIterator = playerBuffs.buffs().values().iterator();
            while (buffIterator.hasNext()) {
                ActiveBuff buff = buffIterator.next();
                if (buff.expireTick > tick) continue;
                buffIterator.remove();
            }

            if (playerBuffs.buffs().isEmpty()) {
                playerIterator.remove();
            }
            playerBuffs.owner().invalidateStatCache();
        }
    }

    /**
     * Drops every buff of the player without recalculating their stats, as when they leave the
     * server.
     */
    public void removeBuffs(SimulatorPlayer simulatorPlayer) {
        players.remove(simulatorPlayer.getId());
    }

    /**
     * @return the tick the duration after the given tick ends at, rounded up to a whole tick
     */
    private static int afterTicks(int tick, Duration duration) {
        long ticks = Math.ceilDiv(duration.toMillis(), MILLIS_PER_TICK);
        return (int) Math.min(Integer.MAX_VALUE, tick + ticks);
    }

    private record PlayerBuffs(SimulatorPlayer owner, Map<String, ActiveBuff> buffs) {
    }

    private static final class ActiveBuff {

        private int stacks;
        private int expireTick;
        /**
         * The stats of all stacks together.
         */
        private List<Stat> stats = List.of();

    }

}
