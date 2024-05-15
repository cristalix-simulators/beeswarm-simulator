package org.matswuuu.shop.singleshop;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.AxisAlignedBBDrawer;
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
@RequiredArgsConstructor
public class SingleShopManager implements InitializableManager {

    Map<String, Set<SingleShop>> shops = new HashMap<>();
    AbstractElement text = new Text("Нажмите §lB §rдля открытия")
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
    SingleShop shop;

    @Override
    public void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            val worldName = worldsManager.getWorldName();
            val pBox = Enginex.getPlayer().getEntityBoundingBox();
            val currentShops = shops.get(worldName);
            if (currentShops == null) return;

            for (val s : currentShops) {
                if (pBox.intersects(s.getAabb())) {
                    show();
                    shop = s;
                    return;
                }
            }

            hide();
            shop = null;
        });

        Overlay.add(element);

        AdvancedModTransfer.registerChannel("bss:load_single_shop", this::loadSingleShop);
    }

    private void loadSingleShop(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val world = data.readString();
            val x = data.readDouble();
            val y = data.readDouble();
            val z = data.readDouble();
            val name = data.readString();
            val localizedName = data.readString();
            val itemStack = data.readItem();
            val amounts = data.readIntArray();
            val honeyCost = data.readLong();
            val itemCost = data.readMap(String.class, int.class);

            val aabb = AxisAlignedBB.of(x - 1, y, z - 1, x + 1, y + 3, z + 1);

            shops.put(world, new HashSet<>());
            shops.get(world).add(new SingleShop(name, localizedName, itemStack,
                    amounts, honeyCost, itemCost, aabb));
        }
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

    public void open() {
        if (shop == null) return;
        shop.getScreen().open();
    }

    public void open(int i) {
        for (val s : shops.values())
            for (val e : s)
                e.getScreen().open();
    }

}
