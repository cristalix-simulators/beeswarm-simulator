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
import org.matswuuu.utils.Utils;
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
public class SingleShopManager implements InitializableManager {

    Map<String, Map<String, PreLoadedSingleShop>> shops = new HashMap<>();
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
    PreLoadedSingleShop shop;

    @Override
    public void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            val worldName = worldsManager.getWorldName();
            val currentShops = shops.get(worldName);
            if (currentShops == null) return;

            val pBox = Enginex.getPlayer().getEntityBoundingBox();
            for (val s : currentShops.values()) {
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

        AdvancedModTransfer.registerChannel("bss:preload_ssshops", this::preLoadSingleShops);
        AdvancedModTransfer.registerChannel("bss:load_sshop", this::loadSingleShop);
        AdvancedModTransfer.registerChannel("bss:update_sshop", this::updateSingleShop);
    }

    private PreLoadedSingleShop getShop(String name) {
        for (val v : shops.values())
            for (val e : v.entrySet())
                if (e.getKey().equals(name)) return e.getValue();

        return null;
    }

    private String getWorld(String shopName) {
        for (val e : shops.entrySet())
            for (val k : e.getValue().keySet())
                if (k.equals(shopName)) return e.getKey();

        return null;
    }

    private void preLoadSingleShops(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val name = data.readString();
            val world = data.readString();
            val x = data.readDouble();
            val y = data.readDouble();
            val z = data.readDouble();
            val aabb = AxisAlignedBB.of(x - 1, y, z - 1, x + 1, y + 3, z + 1);

            shops.putIfAbsent(world, new HashMap<>());
            shops.get(world).put(name, new PreLoadedSingleShop(name, aabb));
        }
    }

    private void loadSingleShop(AdvancedModTransfer data) {
        if (Enginex.getCurrentScreen() == null) return;

        val name = data.readString();
        val preLoadedSingleShop = getShop(name);
        if (preLoadedSingleShop == null) return;

        val localizedName = data.readString();
        val itemStack = data.readItem();
        val amounts = data.readIntArray();
        val itemCost = data.readMap(String.class, int.class);
        val honeyCost = data.readLong();

        val world = getWorld(name);
        if (world == null) return;

        val loadedShop = new LoadedSingleShop(preLoadedSingleShop, localizedName, itemStack,
                amounts, itemCost, honeyCost);
        shops.get(world).put(name, loadedShop);

        loadedShop.open();
    }

    private void updateSingleShop(AdvancedModTransfer data) {
        if (Enginex.getCurrentScreen() == null) return;

        val name = data.readString();
        val world = getWorld(name);
        if (world == null) return;

        val loadedShop = (LoadedSingleShop) shops.get(world).get(name);
        val honeyCost = data.readLong();
        loadedShop.setHoneyCost(honeyCost);
        loadedShop.open();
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
        Utils.openWaitingScreen();

        val outData = new AdvancedModTransfer().writeString(shop.getName());
        if (shop.getClass() == PreLoadedSingleShop.class) outData.send("bss:sshop_request");
        else outData.send("bss:sshop_urequest");
    }

}
