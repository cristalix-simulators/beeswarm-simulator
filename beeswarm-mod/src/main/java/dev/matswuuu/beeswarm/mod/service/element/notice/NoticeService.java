package dev.matswuuu.beeswarm.mod.service.element.notice;

import dev.matswuuu.beeswarm.mod.element.notice.InfoNotice;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.input.RightClick;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import dev.xdark.clientapi.math.RayTraceResult;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;
import java.util.HashSet;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NoticeService implements Manager {

    Collection<InfoNotice<?>> notices = new HashSet<>();
    WorldService worldService;

    private static double getNearestDistance() {
        var nearestDistance = -1.0;
        val result = Enginex.getMinecraft().getMouseOver();

        if (result != null) {
            val hitVec = result.getHitVec();
            val hitPos = new V3(hitVec.getX(), hitVec.getY(), hitVec.getZ());
            val playerPos = Enginex.getGameSettings().getInterpolatedPlayerPos();
            val playerEyePos = new V3(
                    playerPos.getX(),
                    playerPos.getY() + (double) Enginex.getPlayer().getEyeHeight(),
                    playerPos.getZ()
            );
            nearestDistance = result.getType() == RayTraceResult.Type.MISS ?
                    -1.0 : hitPos.squaredDistance(playerEyePos);
        }

        if (nearestDistance == -1.0) nearestDistance = Double.MAX_VALUE;
        return nearestDistance;
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameTickPre.class, event -> {
            val world = worldService.getWorldName();
            var bestDistance = getNearestDistance();

            InfoNotice<?> best = null;
            for (val notice : notices) {
                var noticeWorld = notice.getWorldName();
                if (noticeWorld != null && !noticeWorld.equals(world)) continue;

                val distance = notice.getDistance(bestDistance);
                if (distance != 0 && distance < bestDistance) {
                    bestDistance = distance;
                    best = notice;
                }
            }

            for (val notice : notices) {
                notice.setPlayerHover(notice == best);
            }
        });
        Enginex.registerEvent(RightClick.class, (event) -> {
            if (!Enginex.getMinecraft().inGameHasFocus()) return;
            for (val notice : notices) {
                if (notice.isPlayerHover()) notice.getRunnable().run();
            }
        });
    }

    public void addNotice(InfoNotice<?> notice) {
        notices.add(notice);
        WorldContext.add(notice);
    }

    public void removeNotice(InfoNotice<?> notice) {
        notices.remove(notice);
        WorldContext.remove(notice);
    }

}
