package dev.matswuuu.simulator.beeswarm.sprout;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.PlayerUtils;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.scoreboard.IScoreboardManager;
import gg.cristalix.wada.component.scoreboard.data.Scoreboard;
import org.bukkit.entity.Player;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntSupplier;

/**
 * The scoreboard of a planted {@link Sprout}: its top {@value #SHOWN_DAMAGERS} damage dealers with the
 * damage each of them dealt. The places that will be rewarded when the sprout is defeated are green.
 *
 * <p>Only occupied places are shown. A wada scoreboard has a fixed number of lines, so the
 * scoreboard is rebuilt with one more line whenever a new damage dealer enters the shown places;
 * damage dealers never leave the ranking, so that happens at most {@value #SHOWN_DAMAGERS} times.
 *
 * <p>Wada re-renders the lines every second; the ranking is re-sorted only after new damage.
 */
public class SproutDamageScoreboard {

    public static final int SHOWN_DAMAGERS = 10;

    private final Sprout sprout;
    private final String header;
    private final IntSupplier rewardedDamagers;
    /** Names of the damage dealers, filled asynchronously from their permission contexts. */
    private final Map<UUID, String> names = new ConcurrentHashMap<>();

    private Scoreboard scoreboard;
    private List<Map.Entry<UUID, BigNumber>> ranking = List.of();
    private boolean rankingDirty;

    /**
     * @param rewardedDamagers how many of the top places are rewarded, read on every render
     */
    public SproutDamageScoreboard(Sprout sprout, String header, IntSupplier rewardedDamagers) {
        this.sprout = sprout;
        this.header = header;
        this.rewardedDamagers = rewardedDamagers;
        this.scoreboard = build(0);
    }

    /**
     * Marks the ranking as changed after the player dealt damage to the sprout, and adds a line for
     * a new damage dealer if there is room for one.
     */
    public void onDamage(BeeSwarmPlayer damager) {
        String displayName = PlayerUtils.getDisplayName(damager.getPlayer());
        names.put(damager.getId(), displayName);
        this.rankingDirty = true;

        int lineCount = Math.min(sprout.getDamageByPlayer().size(), SHOWN_DAMAGERS);
        rebuild(lineCount);
    }

    /**
     * The name of the damage dealer, or {@code "?"} while it is still loading or if it failed to load.
     */
    public String getName(UUID damagerId) {
        return names.getOrDefault(damagerId, "?");
    }

    public void show(Player player) {
        Wada.get().getScoreboardManager().show(scoreboard, player);
    }

    public void hide(Player player) {
        Wada.get().getScoreboardManager().remove(scoreboard, player);
    }

    /**
     * Hides the scoreboard from everyone it is shown to.
     */
    public void remove() {
        Wada.get().getScoreboardManager().remove(scoreboard);
    }

    /**
     * Replaces the scoreboard with one of {@code lineCount} lines, shown to everyone the old one was.
     */
    private void rebuild(int lineCount) {
        IScoreboardManager scoreboardManager = Wada.get().getScoreboardManager();
        List<Player> viewers = scoreboardManager.getScoreboardPlayers(scoreboard);
        scoreboardManager.remove(scoreboard);
        scoreboard = build(lineCount);
        if (!viewers.isEmpty()) {
            scoreboardManager.show(scoreboard, viewers);
        }
    }

    private Scoreboard build(int lineCount) {
        Scoreboard.Builder builder = Scoreboard.builder().header(header);
        for (int i = 0; i < lineCount; i++) {
            int place = i;
            builder.dynamicLine(() -> left(place), () -> right(place));
        }
        return builder.build();
    }

    private List<Map.Entry<UUID, BigNumber>> getRanking() {
        if (rankingDirty) {
            ranking = sprout.getTopDamagers(SHOWN_DAMAGERS);
            rankingDirty = false;
        }
        return ranking;
    }

    private String left(int place) {
        UUID damagerId = getRanking().get(place).getKey();
        return color(place) + (place + 1) + ". " + getName(damagerId);
    }

    private String right(int place) {
        return color(place) + getRanking().get(place).getValue().getFormatted();
    }

    private String color(int place) {
        return place < rewardedDamagers.getAsInt() ? "§a" : "§7";
    }

}
