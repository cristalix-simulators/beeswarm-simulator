package dev.matswuuu.beeswarm.hive.bee.ability.tokenlink;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.hive.bee.ability.Ability;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.line.Line;
import dev.matswuuu.sprukkit.utils.line.LineDrawer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.V3;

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
