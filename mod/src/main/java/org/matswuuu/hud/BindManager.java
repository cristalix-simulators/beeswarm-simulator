package org.matswuuu.hud;

import dev.xdark.clientapi.event.Event;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.event.input.KeyPress;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.settings.KeyBinding;
import lombok.Getter;
import lombok.Setter;
import lombok.val;
import org.matswuuu.structure.Structure;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
public class BindManager {
    public static UUID structureUuid;

    public BindManager() {
        for (int i = 1; i <= 5; i++) createBind(i);

        Enginex.registerEvent(KeyPress.class, event -> {
            switch (event.getKey()) {
                case 1: // 1
                    new ModTransfer().send("beeswarm:sprinkler");
                    break;
                case 18: // E
                    openInventory();
                    break;
                case 48:
                    if (structureUuid != null)
                        new ModTransfer()
                                .writeUUID(structureUuid)
                                .send("bss:structure_press");
                    break;
            }
        });

        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if ((event.getScreen() instanceof InventorySurvivalScreen)) {
                event.setCancelled(true);
                openInventory();
            }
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
        new ModTransfer().send("bss:open_inv");
    }
}
