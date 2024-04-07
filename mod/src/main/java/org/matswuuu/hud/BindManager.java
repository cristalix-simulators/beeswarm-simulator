package org.matswuuu.hud;

import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.matswuuu.hud.selection.Selection;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.screens.badges.BadgeManager;
import org.matswuuu.screens.quests.QuestManager;
import org.matswuuu.structure.StructureManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.LinkedList;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BindManager {
    InventoryManager inventoryManager;
    BadgeManager badgeManager = new BadgeManager();
    QuestManager questManager = new QuestManager();

    @NonFinal
    Selection worldSelection;

    public BindManager(InventoryManager inventoryManager, StructureManager structureManager) {
        this.inventoryManager = inventoryManager;

        for (int i = 1; i <= 5; i++)
            createBind(i);

        Enginex.registerEvent(KeyPress.class, event -> {
            switch (event.getKey()) {
                case Keyboard.KEY_1:
                    worldSelection.open();
                    break;
                case Keyboard.KEY_2:
                    questManager.open();
                    break;
                case Keyboard.KEY_3:
                    badgeManager.open();
                    break;
                case Keyboard.KEY_4: // stats
                    break;
                case Keyboard.KEY_5:
                    new ModTransfer().send("bss:place_sprinkler");
                    break;
                case Keyboard.KEY_E:
                    openInventory();
                    break;
                case Keyboard.KEY_B:
                    structureManager.open();
                    break;
            }
        });

        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if (!(event.getScreen() instanceof InventorySurvivalScreen) ||
                    Enginex.getPlayer().isCreative()) return;

            event.setCancelled(true);
            openInventory();
        });

        ModTransfer.registerChannel("bss:load_worlds_gui", data -> {
            val names = new LinkedList<String>();
            val labels = new LinkedList<String>();
            val descriptions = new LinkedList<String>();

            while (data.isReadable()) {
                names.add(data.readString());
                labels.add(data.readString());
                descriptions.add(data.readString());
            }

            worldSelection = new Selection(names, labels, descriptions);
        });
    }

    private void createBind(int index) {
        val text = (Text) new Text(String.valueOf(index))
                .setSize(new V3(15, 15))
                .setPos(new V3(-5, -5))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val rectangle = (CarvedRectangle) new CarvedRectangle(2)
                .setOriginAndAlign(Relative.BOTTOM)
                .setSize(new V3(45, 45))
                .setPos(new V3(-210 + 70 * index, -10))
                .setColor(Palette.BLACK.alpha(0.62))
                .addChild(text);

        Overlay.add(rectangle);
    }

    private void openInventory() {
        inventoryManager.openInventory();
    }
}
