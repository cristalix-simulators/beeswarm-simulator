package org.matswuuu.structure;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.AxisAlignedBBDrawer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StructureManager implements InitializableManager {
    
    Map<String, Map<UUID, AxisAlignedBB>> aabbs = new HashMap<>();
    AbstractElement text = new Text("Нажмите §lB §rдля использования")
            .setOriginAndAlign(Relative.CENTER);
    AbstractElement element = new CarvedRectangle(5, 1)
            .setSize(new V3(340, 50))
            .setPos(new V3(0, 65))
            .setColor(Palette.GREY_DARK.alpha(0.7))
            .setOriginAndAlign(Relative.TOP)
            .addChild(text)
            .setEnabled(false);
    WorldsManager worldsManager;

    @NonFinal
    boolean enabled;
    @NonFinal
    UUID structureUuid;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:load_structures", this::loadStructures);

        Enginex.registerEvent(GameLoop.class, event -> {
            val worldName = worldsManager.getWorldName();
            if (!aabbs.containsKey(worldName)) return;

            val pBox = Enginex.getPlayer().getEntityBoundingBox();
            val currentAabbs = aabbs.get(worldName).entrySet();

            for (val e : currentAabbs) {
                if (pBox.intersects(e.getValue())) {
                    show();
                    structureUuid = e.getKey();
                    return;
                }
            }

            hide();
            structureUuid = null;
        });

        Overlay.add(element);
    }

    private void show() {
        if (enabled) return;
        enabled = true;
        element.setEnabled(true);

        val size = element.getSize();
        val scale = element.getScale();
        val currentSizeY = size.getY();
        Animation.play(element, "show", 0.2, (e, progress) -> {
            element.setAlpha(progress);
            scale.set(0.75 + 0.25 * progress);
            size.setY(currentSizeY  * progress);
        });
    }

    private void hide() {
        if (!enabled) return;
        enabled = false;

        val scale = element.getScale();
        val clip = Animation.play(element, "close", 0.2, (e, progress) -> {
            scale.set(1 - 0.25 * progress);
            element.setAlpha(1 - progress);
        });
        clip.onComplete((e) -> e.setEnabled(false));
    }

    public void loadStructures(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val world = data.readString();
            val uuid = data.readUUID();
            val x1 = data.readDouble();
            val y1 = data.readDouble();
            val z1 = data.readDouble();
            val x2 = data.readDouble();
            val y2 = data.readDouble();
            val z2 = data.readDouble();

            val aabb = AxisAlignedBB.of(x1, y1, z1, x2, y2, z2);
                aabbs.putIfAbsent(world, new HashMap<>());
            aabbs.get(world).put(uuid, aabb);
        }
    }

    public void open() {
        if (structureUuid == null) return;

        new AdvancedModTransfer()
                .writeUUID(structureUuid)
                .send("bss:structure_press");
    }
    
}
