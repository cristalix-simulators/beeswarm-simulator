package org.matswuuu.hud.bind;

import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.matswuuu.badges.BadgeScreen;
import org.matswuuu.hud.world.WorldSelection;
import org.matswuuu.hud.settings.SettingsManager;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.badges.BadgeManager;
import org.matswuuu.inventory.InventoryScreen;
import org.matswuuu.particle.sprinkler.SprinklerManager;
import org.matswuuu.quests.QuestManager;
import org.matswuuu.quests.QuestScreen;
import org.matswuuu.structure.StructureManager;
import org.matswuuu.utils.ZeroConsumer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BindManager {

    BadgeManager badgeManager = new BadgeManager();
    QuestManager questManager = new QuestManager();
    SettingsManager settingsManager = new SettingsManager();
    InventoryManager inventoryManager;

    Set<Bind> binds = new HashSet<>();
    HorizontalLayout layout = (HorizontalLayout) new HorizontalLayout(10)
            .setPos(new V3(0, -10))
            .setOriginAndAlign(Relative.BOTTOM);

    @NonFinal
    WorldSelection worldSelection;

    public BindManager(InventoryManager inventoryManager, StructureManager structureManager) {
        this.inventoryManager = inventoryManager;

        Overlay.add(layout);

        createBind("E", InventoryScreen.key, inventoryManager::openInventory);
        createBind("1", WorldSelection.key, () -> worldSelection.open());
        createBind("2", QuestScreen.key, questManager::open);
        createBind("3", BadgeScreen.key, badgeManager::open);
        createBind("4", Keyboard.KEY_4, settingsManager::open);
        createBind("5", SprinklerManager.key, () ->
                new ModTransfer().send("bss:place_sprinkler"));

        Enginex.registerEvent(KeyPress.class, event -> {
            val key = event.getKey();

            if (key == Keyboard.KEY_B) {
                structureManager.open();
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

        ModTransfer.registerChannel("bss:load_worlds_gui", this::loadWorlds);
        ModTransfer.registerChannel("bss:unlock_worlds", this::unlockWorlds);
    }

    private void createBind(String keyName, int key, ZeroConsumer onKeyPress) {
        val bind = new Bind(keyName, key, onKeyPress);

        binds.add(bind);
        layout.addChild(bind);
    }

    private void loadWorlds(ModTransfer data) {
        worldSelection = new WorldSelection();

        while (data.isReadable()) {
            val worldName = data.readString();
            val label = data.readString();
            val description = data.readString();

            worldSelection.addWorld(worldName, label, description);
        }

    }

    private void unlockWorlds(ModTransfer data) {
        while (data.isReadable()) {
            val worldName = data.readString();
            val available = data.readBoolean();

            worldSelection.unlock(worldName, available);
        }

    }

}
