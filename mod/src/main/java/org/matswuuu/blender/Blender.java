package org.matswuuu.blender;


import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.Getter;
import lombok.val;
import org.checkerframework.checker.units.qual.A;
import org.matswuuu.hud.BindManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.AnimationClip;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class Blender {
    private static final AbstractElement text = new Text("Нажмите §lB §rдля открытия")
            .setOriginAndAlign(Relative.CENTER);
    private static final AbstractElement bgRectangle = new CarvedRectangle(5, 0)
            .setSize(new V3(280, 50))
            .setColor(Palette.GREY_DARK.alpha(0.7))
            .setOriginAndAlign(Relative.TOP)
            .addChild(text);

    @Getter
    private static boolean blenderWorld;

    public static void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            if (!blenderWorld) {
                Overlay.remove(bgRectangle);
                BindManager.setOpenBlender(false);
                return;
            }

            val pBox = Enginex.getPlayer().getEntityBoundingBox();
            val aabb = AxisAlignedBB.of(
                    0, 100, 0,
                    1, 103, 1
            );

            val children = Overlay.get().getChilds();
                if (pBox.intersects(aabb)) {
                if (!children.contains(bgRectangle)) {
                    Overlay.add(bgRectangle);

                    Animation.play(bgRectangle, "1", 0.3, (e, p) -> {
                        val m = 70 * p;
                        bgRectangle.setPos(new V3(0, m));
                        bgRectangle.setAlpha(p);
                    });

                    BindManager.setOpenBlender(true);
                }
            } else {
                if (children.contains(bgRectangle)) {
                    val clip = Animation.play(bgRectangle, "2", 0.1, (e, p) -> {
                        val m = bgRectangle.getPos().getY() - 70 * p;
                        bgRectangle.setPos(new V3(0, m));
                        bgRectangle.setAlpha(bgRectangle.getAlpha() - p);
                    });

                    clip.onComplete(Overlay::remove);

                    BindManager.setOpenBlender(false);
                }
            }
        });
    }

    public static void control(ModTransfer data) {
        blenderWorld = data.readBoolean();
    }
}
