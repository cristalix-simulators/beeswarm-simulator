package org.matswuuu.structure;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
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

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StructureManager {
    Map<UUID, Structure> aabbs = new HashMap<>();

    AbstractElement text = new Text("Нажмите §lB §rдля использования")
            .setOriginAndAlign(Relative.CENTER);
    AbstractElement element = new CarvedRectangle(5, 0)
            .setSize(new V3(340, 50))
            .setColor(Palette.GREY_DARK.alpha(0.7))
            .setOriginAndAlign(Relative.TOP)
            .addChild(text);

    public StructureManager() {
        ModTransfer.registerChannel("bss:load_structures", this::loadStructures);

        Enginex.registerEvent(GameLoop.class, event -> {
            val pBox = Enginex.getPlayer().getEntityBoundingBox();

            for (val e : aabbs.entrySet()) {
                if (pBox.intersects(e.getValue().getAabb())) {
                    show(e);
                    break;
                } else
                    hide();
            }
        });
    }

    private void show(Map.Entry<UUID, Structure> entry) {
        val children = Overlay.get().getChilds();
        if (children.contains(element)) return;

        Overlay.add(element);

        Animation.play(element, "1", 0.5, (e, p) -> {
            element.getPos().setY(70 * p);
            element.setAlpha(p);
        });

        BindManager.structure = entry;
    }

    private void hide() {
        val children = Overlay.get().getChilds();
        if (!children.contains(element)) return;

        val clip = Animation.play(element, "1", 0.5, (e, p) -> {
            element.getPos().setY(-70 * p);
            element.setAlpha(element.getAlpha() - p);
        });

        clip.onStop(Overlay::remove);

        BindManager.structure = null;
    }

    public void loadStructures(ModTransfer data) {
        aabbs.clear();

        while (data.isReadable()) {
            val uuid = data.readUUID();
            val channel = data.readString();
            val x1 = data.readDouble();
            val y1 = data.readDouble();
            val z1 = data.readDouble();
            val x2 = data.readDouble();
            val y2 = data.readDouble();
            val z2 = data.readDouble();

            val aabb = AxisAlignedBB.of(x1, y1, z1, x2, y2, z2);
            aabbs.put(uuid, new Structure(aabb, channel));
        }
    }
}
