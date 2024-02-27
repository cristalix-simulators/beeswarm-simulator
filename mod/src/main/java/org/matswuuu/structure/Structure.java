package org.matswuuu.structure;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.Getter;
import lombok.val;
import lombok.var;
import org.matswuuu.hud.BindManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Structure {
    private static final Set<AxisAlignedBB> aabbs = new HashSet<>();

    private static final AbstractElement text = new Text("Нажмите §lB §rдля использования")
            .setOriginAndAlign(Relative.CENTER);
    private static final AbstractElement element = new CarvedRectangle(5, 0)
            .setSize(new V3(340, 50))
            .setColor(Palette.GREY_DARK.alpha(0.7))
            .setOriginAndAlign(Relative.TOP)
            .addChild(text);

    @Getter
    private static String world;

    public static void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            val pBox = Enginex.getPlayer().getEntityBoundingBox();

            var intersects = false;
            AxisAlignedBB aabb = null;
            for (val a : aabbs)
                if (pBox.intersects(a)) {
                    intersects = true;
                    aabb = a;
                }

            if (intersects) show(aabb);
            else hide();
        });
    }

    private static void show(AxisAlignedBB aabb) {
        val children = Overlay.get().getChilds();
        if (children.contains(element)) return;

        Overlay.add(element);

        Animation.play(element, "1", 0.3, (e, p) -> {
            element.getPos().setY(70 * p);
            element.setAlpha(p);
        });

        BindManager.setAabb(aabb);
    }

    private static void hide() {
        val children = Overlay.get().getChilds();
        if (!children.contains(element)) return;

        val clip = Animation.play(element, "1", 0.1, (e, p) -> {
            val pos = element.getPos();
            pos.setY(pos.getY() - 70 * p);
            element.setAlpha(element.getAlpha() - p);
        });

        clip.onStop(Overlay::remove);

        BindManager.setAabb(null);
    }

    public static void setAabbs(ModTransfer data) {
        aabbs.clear();
        world = data.readString();

        while (data.getBuffer().nioBuffer().limit() > 0) {
            val x1 = data.readDouble();
            val y1 = data.readDouble();
            val z1 = data.readDouble();
            val x2 = data.readDouble();
            val y2 = data.readDouble();
            val z2 = data.readDouble();

            val aabb = AxisAlignedBB.of(x1, y1, z1, x2, y2, z2);

            aabbs.add(aabb);
        }
    }
}
