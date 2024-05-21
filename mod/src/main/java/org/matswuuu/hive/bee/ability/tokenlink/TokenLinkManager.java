package org.matswuuu.hive.bee.ability.tokenlink;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.line.Line;
import org.matswuuu.utils.line.LineDrawer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class TokenLinkManager implements InitializableManager {

    BeeManager beeManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:token_link", this::tokenLink);
    }

    private void tokenLink(AdvancedModTransfer data) {
        val point1 = new V3(data.readInt() + 0.5, data.readInt(), data.readInt());

        for (val t : new HashSet<>(beeManager.getTokens().values())) {
            val line = new Line(point1, t.getEntityV3(), 3, Palette.WHITE.getColor(), 15, TimeUnit.MILLISECONDS);
            t.collisionStateChange(true);

            LineDrawer.add(line);
        }
    }

}
