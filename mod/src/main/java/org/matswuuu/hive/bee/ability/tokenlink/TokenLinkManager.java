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

import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class TokenLinkManager {

    BeeManager beeManager;

    public TokenLinkManager(BeeManager beeManager) {
        this.beeManager = beeManager;

        ModTransfer.registerChannel("bss:token_link", this::tokenLink);
    }

    private void tokenLink(ModTransfer data) {
        for (val t : beeManager.getTokens()) {
            val line = new Line(V3.playerPos, t.getEntityV3(), 1.5f, Palette.WHITE.getColor(), 1, TimeUnit.SECONDS);
            line.onRemove(l -> t.collisionStateChanges(true));

            LineDrawer.add(line);
        }
    }

}
