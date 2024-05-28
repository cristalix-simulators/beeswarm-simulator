package org.matswuuu.hud;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.matswuuu.glossary.bee.BeeGlossaryScreen;
import org.matswuuu.glossary.bee.BeeGlossaryManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.invoice.InvoiceManager;
import org.matswuuu.invoice.InvoiceScreen;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.element.AbstractLayout;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HudManager implements InitializableManager {

    Map<Integer, EmptyConsumer> elements = new HashMap<>();
    AbstractLayout layout = new VerticalLayout(5);
    InvoiceManager invoiceManager;
    BeeGlossaryManager beeGlossaryManager;

    @NonFinal
    boolean hideState;

    @Override
    public void initialize() {
        createElement("beeswarm.hud.donate", "I", InvoiceScreen.key, invoiceManager::open);
        createElement("beeswarm.hud.beeglossary", "U", BeeGlossaryScreen.key, beeGlossaryManager::openGlossary);
        createElement("beeswarm.hud.hideplayers", "H", Keyboard.KEY_H, () -> {
            hideState = !hideState;
            new AdvancedModTransfer().writeBoolean(hideState).send("bss:hide_players");
        });

        layout.setPos(new V3(-10, -30))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        Overlay.add(layout);
    }

    private void createElement(String description, String keyName, int key, EmptyConsumer consumer) {
        val descriptionElement = new Text(description)
                .setPos(new V3(-170, 0))
                .setOriginAndAlign(Relative.LEFT);

        val keyElement = new Text("[" + keyName + "]")
                .setPos(new V3(1, 0))
                .setColor(Palette.YELLOW_LIGHT)
                .setOriginAndAlign(Relative.CENTER);

        val carved = new CarvedRectangle(2)
                .setOutlineColor(Palette.GREY_DARK)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(38, 26))
                .addChild(descriptionElement, keyElement);

        elements.put(key, consumer);
        layout.addChild(carved);
    }

}
