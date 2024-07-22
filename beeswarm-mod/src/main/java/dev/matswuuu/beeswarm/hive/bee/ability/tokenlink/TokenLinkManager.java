package dev.matswuuu.beeswarm.hive.bee.ability.tokenlink;

import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.event.entity.EntityCollisionChangeEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.Ability;
import dev.matswuuu.beeswarm.utils.line.Line;
import dev.matswuuu.beeswarm.utils.line.LineDrawer;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class TokenLinkManager implements Manager {

    EntityManager entityManager;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:token_link", V3.class, this::tokenLink);
    }

    private void tokenLink(V3 v3) {
        v3.add(0, 0.5, 0);
        for (val entity : entityManager.getEntities(Ability.class)) {
            val line = new Line(v3, entity.getLocation().add(0, 1, 0).getV3(), 3,
                    Palette.WHITE, 500, TimeUnit.MILLISECONDS);
            LineDrawer.add(line);
            new EntityCollisionChangeEvent(entity, true).call();
        }
    }

}
