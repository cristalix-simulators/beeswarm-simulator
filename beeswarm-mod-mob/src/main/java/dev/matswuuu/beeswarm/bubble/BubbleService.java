package dev.matswuuu.beeswarm.bubble;

import dev.matswuuu.beeswarm.flame.Flame;
import dev.matswuuu.beeswarm.world.ElementWorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.val;

import java.util.HashSet;
import java.util.Set;

@Component
public class BubbleService implements Manager {

    Set<Bubble> bubbles = new HashSet<>();

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameLoop.class, event -> {
            val playerBB = Enginex.getPlayer().getEntityBoundingBox();
            val minX = playerBB.getMinX();
            val minY = playerBB.getMinY();
            val minZ = playerBB.getMinZ();
            val maxX = playerBB.getMaxX();
            val maxY = playerBB.getMaxY();
            val maxZ = playerBB.getMaxZ();

            val current = System.currentTimeMillis();
            bubbles.removeIf(bubble -> {
                val bubbleBB = bubble.getGenericThis().updateAndGetBoundingBox();
                if (bubbleBB.intersects(minX, minY, minZ, maxX, maxY, maxZ)) {
                    popBubble(bubble);
                    return true;
                }

                if (current > bubble.getRemoveTime()) {
                    WorldContext.remove(bubble);
                    return true;
                } else {
                    return false;
                }
            });
        });
    }

    public void spawnBubble(Bubble bubble) {
        bubbles.add(bubble);
        bubble.registerEvent(ElementWorldChangeEvent.class, event -> {
            bubbles.remove(bubble);
            WorldContext.remove(bubble);
        });
        WorldContext.add(bubble);
    }

    private void popBubble(Bubble bubble) {
        Animation.play(bubble, "radius", 0.4, EasingFunc.EASE_OUT_QUAD, (e, progress) ->
                        e.setColor(e.getColor().interpolateProgressColor(Palette.BLUE_28, progress))
                                .setRadius((float) (16 + 8 * progress))
                )
                .playAfter(SimpleAnimation.clipColor(bubble, Palette.BLUE_LIGHT_28, 0.02, EasingFunc.EASE_IN_EXPO))
                .onComplete(WorldContext::remove);
    }

}
