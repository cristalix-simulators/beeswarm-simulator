package org.matswuuu.hive.bee.ability.tokenlink;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.ability.Ability;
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

    EntityManager entityManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:token_link", this::tokenLink);
    }

    private void tokenLink(AdvancedModTransfer data) {
        val point1 = new V3(data.readInt(), data.readInt() + 0.5, data.readInt());

        for (val t : entityManager.getEntities(Ability.class)) {
            val line = new Line(point1, t.getEntityV3().add(0, 1, 0), 3,
                    Palette.WHITE.getColor(), 500, TimeUnit.MILLISECONDS);
            LineDrawer.add(line);

            t.collisionStateChange(true);
        }
    }

}
