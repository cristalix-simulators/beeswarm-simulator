package org.matswuuu.hud.overlay;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.matswuuu.bind.BindManager;
import org.matswuuu.glossary.bee.BeeGlossaryScreen;
import org.matswuuu.glossary.bee.BeeGlossaryManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.invoice.InvoiceManager;
import org.matswuuu.invoice.InvoiceScreen;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HudManager implements InitializableManager {

    VerticalLayout layout = new VerticalLayout(5);
    BindManager bindManager;
    InvoiceManager invoiceManager;
    BeeGlossaryManager beeGlossaryManager;

    @Override
    public void initialize() {
        createElement("beeswarm.hud.donate", "I", InvoiceScreen.key, invoiceManager::open);
        createElement("beeswarm.hud.beeglossary", "U", BeeGlossaryScreen.key, beeGlossaryManager::openGlossary);
        createElement("beeswarm.hud.hideplayers", "H", Keyboard.KEY_H, () -> Utils.sendCommand("hideplayers"));

        layout.setPos(new V3(-10, -30)).setOriginAndAlign(Relative.BOTTOM_RIGHT);
        Overlay.add(layout);
    }

    private void createElement(String description, String keyName, int key, EmptyConsumer consumer) {
        val element = new HudElement(key, consumer, description, keyName);

        bindManager.add(element);
        layout.addChild(element);
    }

}
