package org.matswuuu.hive.bee.ability.tokenlink;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.utils.line.Line;
import org.matswuuu.utils.line.LineDrawer;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class TokenLinkManager {

    BeeManager beeManager;

    public TokenLinkManager(BeeManager beeManager) {
        this.beeManager = beeManager;

        ModTransfer.registerChannel("bss:token_link", this::tokenLink);
    }

    private void tokenLink(ModTransfer data) {
        val point1 = new V3(data.readInt() + 0.5, data.readInt(), data.readInt());

        for (val t : new HashSet<>(beeManager.getTokens())) {
            val line = new Line(point1, t.getEntityV3(), 3, Palette.WHITE.getColor(), 15, TimeUnit.MILLISECONDS);
            t.collisionStateChanges(true);

            LineDrawer.add(line);
        }
    }

}
