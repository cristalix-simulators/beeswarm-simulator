package org.matswuuu.hud.bind;

import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.matswuuu.badge.BadgeScreen;
import org.matswuuu.hud.world.WorldSelection;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.badge.BadgeManager;
import org.matswuuu.inventory.InventoryScreen;
import org.matswuuu.invoice.InvoiceManager;
import org.matswuuu.invoice.InvoiceScreen;
import org.matswuuu.particle.sprinkler.SprinklerManager;
import org.matswuuu.quest.QuestManager;
import org.matswuuu.quest.QuestScreen;
import org.matswuuu.shop.singleshop.SingleShopManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BindManager implements InitializableManager {

    Set<Bind> binds = new HashSet<>();
    HorizontalLayout layout = (HorizontalLayout) new HorizontalLayout(10)
            .setPos(new V3(0, -10))
            .setOriginAndAlign(Relative.BOTTOM);
    InventoryManager inventoryManager;
    SingleShopManager singleShopManager;
    BadgeManager badgeManager;
    QuestManager questManager;
    InvoiceManager invoiceManager;

    @NonFinal
    WorldSelection worldSelection;

    @Override
    public void initialize() {
        Overlay.add(layout);

        createBind("E", InventoryScreen.key, inventoryManager::openInventory);
        createBind("1", WorldSelection.key, () -> worldSelection.open());
        createBind("2", QuestScreen.key, questManager::open);
        createBind("3", BadgeScreen.key, badgeManager::open);
        createBind("4", SprinklerManager.key, () ->
                Utils.sendCommand("placesprinkler"));
        createBind("5", InvoiceScreen.key, invoiceManager::open);

        Enginex.registerEvent(KeyPress.class, event -> {
            val key = event.getKey();

            if (key == Keyboard.KEY_B) {
                singleShopManager.open();
                return;
            }

            for (val bind : binds) {
                if (bind.getKey() == key) bind.getOnKeyPress().accept();
            }
        });

        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if (!(event.getScreen() instanceof InventorySurvivalScreen) ||
                    Enginex.getPlayer().isCreative()) return;

            event.setCancelled(true);
            inventoryManager.openInventory();
        });

        AdvancedModTransfer.registerChannel("bss:load_worlds_gui", this::loadWorlds);
        AdvancedModTransfer.registerChannel("bss:unlock_worlds", this::unlockWorlds);
    }

    private void createBind(String keyName, int key, EmptyConsumer onKeyPress) {
        val bind = new Bind(keyName, key, onKeyPress);

        binds.add(bind);
        layout.addChild(bind);
    }

    private void loadWorlds(AdvancedModTransfer data) {
        worldSelection = new WorldSelection();

        while (data.isReadable()) {
            val worldName = data.readString();
            val label = data.readString();
            val description = data.readString();

            worldSelection.addWorld(worldName, label, description);
        }

    }

    private void unlockWorlds(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val worldName = data.readString();
            val available = data.readBoolean();

            worldSelection.unlock(worldName, available);
        }

    }
    
}
