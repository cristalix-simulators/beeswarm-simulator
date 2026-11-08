package dev.matswuuu.simulator.beeswarm.sprout;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.PlayerUtils;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.scoreboard.data.Scoreboard;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The scoreboard of a planted {@link Sprout}: the time left until it is removed, its current and
 * maximum health, and its top {@value #SHOWN_DAMAGERS} damage dealers with the
 * damage each of them dealt. The numbers of the places that will be rewarded when the sprout is
 * defeated are green.
 *
 * <p>The scoreboard is built once with {@value #SHOWN_DAMAGERS} dynamic lines; a place that is not
 * occupied yet renders as an empty line.
 *
 * <p>Wada re-renders the lines every second; the ranking is re-sorted only after new damage.
 */
public class SproutDamageScoreboard {

    public static final int SHOWN_DAMAGERS = 10;

    private final Sprout sprout;
    private final int rewardedDamagers;
    private final Map<UUID, String> names = new HashMap<>();
    private final Scoreboard scoreboard;

    private volatile List<Map.Entry<UUID, BigNumber>> ranking = List.of();
    private volatile boolean rankingDirty;

    public SproutDamageScoreboard(Sprout sprout, String header, int rewardedDamagers) {
        this.sprout = sprout;
        this.rewardedDamagers = rewardedDamagers;
        this.scoreboard = build(header);
    }

    /**
     * Marks the ranking as changed after the player dealt damage to the sprout.
     */
    public void onDamage(BeeSwarmPlayer damager) {
        names.put(damager.getId(), PlayerUtils.getDisplayName(damager.getPlayer()));
        this.rankingDirty = true;
    }

    /**
     * The name of the damage dealer, or {@code "?"} if it is not known.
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

    private Scoreboard build(String header) {
        Scoreboard.Builder builder = Scoreboard.builder()
                .header(header)
                .dynamicLineRight("\uE19A Здоровье", this::health)
                .dynamicLineRight("\uE0C4 Время", this::timeLeft)
                .empty();
        for (int i = 0; i < SHOWN_DAMAGERS; i++) {
            int place = i;
            builder.dynamicLine(() -> left(place), () -> right(place));
        }
        return builder.build();
    }

    private String timeLeft() {
        long seconds = Math.max(0, sprout.getRemoveTimeMillis() - System.currentTimeMillis()) / 1000;
        long hours = seconds / 3600;
        long minutes = seconds % 3600 / 60;
        long secs = seconds % 60;
        return hours > 0
                ? "§e%d:%02d:%02d".formatted(hours, minutes, secs)
                : "§e%02d:%02d".formatted(minutes, secs);
    }

    private String health() {
        return "§c%s §7/ §c%s".formatted(sprout.getHealth().getFormatted(), sprout.getMaxHealth().getFormatted());
    }

    private List<Map.Entry<UUID, BigNumber>> getRanking() {
        if (rankingDirty) {
            rankingDirty = false;
            ranking = sprout.getTopDamagers(SHOWN_DAMAGERS);
        }
        return ranking;
    }

    private String left(int place) {
        List<Map.Entry<UUID, BigNumber>> ranking = getRanking();
        if (place >= ranking.size()) {
            return "";
        }
        String color = place < rewardedDamagers ? "§a" : "§c";
        return "%s%d. §f%s".formatted(color, place + 1, getName(ranking.get(place).getKey()));
    }

    private String right(int place) {
        List<Map.Entry<UUID, BigNumber>> ranking = getRanking();
        if (place >= ranking.size()) {
            return "";
        }
        return ranking.get(place).getValue().getFormatted();
    }

}
