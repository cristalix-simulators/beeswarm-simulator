package org.matswuuu.leaderboard.data;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.board.Board;
import ru.cristalix.wada.module.board.BoardModule;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Leaderboard {

    Board board;
    String[] keys;

    public Leaderboard(Location location, String title, List<LeaderboardColumn> columns) {
        var builder = Wada.get().getBoardModule().boardBuilder()
                .location(location)
                .title(title);

        var keys = new ArrayList<String>();
        for (var column : columns) {
            builder.addColumn(column.name(), column.size());
            keys.add(column.key());
        }

        this.board = builder.build();
        this.keys = keys.toArray(new String[0]);
    }

}
