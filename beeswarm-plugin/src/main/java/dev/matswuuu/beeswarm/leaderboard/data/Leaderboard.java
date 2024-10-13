package dev.matswuuu.beeswarm.leaderboard.data;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.board.Board;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Leaderboard {

    Board board;
    LeaderboardKey sortKey;
    String[] keys;

    public Leaderboard(Location location, String title,
                       LeaderboardKey sortKey, List<LeaderboardColumn> columns) {
        location.add(0.5, 0.1, 0.5);
        location.setYaw(location.getYaw() + 180);

        var builder = Wada.get().getBoardModule().boardBuilder()
                .location(location)
                .title(title);

        var keys = new ArrayList<String>();
        for (var column : columns) {
            builder.addColumn(column.name(), column.size());
            keys.add(column.key());
        }

        this.board = builder.build();
        this.sortKey = sortKey;
        this.keys = keys.toArray(new String[0]);
    }

}
