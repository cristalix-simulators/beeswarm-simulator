package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.simulator.util.TimeUtils;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.scoreboard.data.Scoreboard;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * The scoreboard of the ant challenge, shown to every player taking it: their round, the pollen the
 * round asks for, their points and the time left. One scoreboard serves everyone, each viewer seeing
 * their own challenge; Wada re-renders its lines every second.
 */
final class AntChallengeScoreboard {

    private static final String HEADER = "§cМуравьиное испытание";

    private final Function<UUID, Optional<AntChallengeSession>> sessions;
    private final Scoreboard scoreboard;

    AntChallengeScoreboard(Function<UUID, Optional<AntChallengeSession>> sessions) {
        this.sessions = sessions;
        this.scoreboard = Scoreboard.builder()
                .header(HEADER)
                .dynamicLineRight("\uE0D2 Раунд", (Player player) -> line(player, session -> "§e" + session.getRound()))
                .dynamicLineRight("\uE3C7 Пыльца", (Player player) -> line(player, session ->
                        "§e%s §7/ §e%s".formatted(session.getCollected().getFormatted(), session.getRequired().getFormatted())))
                .dynamicLineRight("\uE1A6 Очки", (Player player) -> line(player, session -> "§a" + session.getPoints()))
                .dynamicLineRight("\uE0C4 Время", (Player player) -> line(player, AntChallengeScoreboard::timeLeft))
                .build();
    }

    void show(Player player) {
        Wada.get().getScoreboardManager().show(scoreboard, player);
    }

    void hide(Player player) {
        Wada.get().getScoreboardManager().remove(scoreboard, player);
    }

    private String line(Player player, Function<AntChallengeSession, String> line) {
        return sessions.apply(player.getUniqueId()).map(line).orElse("");
    }

    private static String timeLeft(AntChallengeSession session) {
        return "§e" + TimeUtils.formatClock(TimeUnit.MILLISECONDS, session.getMillisLeft(System.currentTimeMillis()));
    }

}
