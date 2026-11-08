package dev.matswuuu.simulator.beeswarm.sprout;

import dev.matswuuu.simulator.number.BigNumber;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.scoreboard.IScoreboardManager;
import gg.cristalix.wada.component.scoreboard.data.Scoreboard;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
    /** Names of the damage dealers, remembered while they are online so they stay shown after they leave. */
    private final Map<UUID, String> names = new HashMap<>();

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
    public void onDamage(UUID damagerId) {
        names.computeIfAbsent(damagerId, id -> {
            Player player = Bukkit.getPlayer(id);
            return player == null ? null : player.getName();
        });
        rankingDirty = true;

        int lineCount = Math.min(sprout.getDamageByPlayer().size(), SHOWN_DAMAGERS);
        if (lineCount > scoreboard.getLines().size()) {
            rebuild(lineCount);
        }
    }

    /**
     * The remembered name of the damage dealer, or {@code "?"} if they were never seen online.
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
