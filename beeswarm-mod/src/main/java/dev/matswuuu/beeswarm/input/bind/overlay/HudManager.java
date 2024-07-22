package dev.matswuuu.beeswarm.input.bind.overlay;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import dev.matswuuu.sprukkit.input.bind.Bind;
import dev.matswuuu.sprukkit.input.bind.BindManager;
import dev.matswuuu.sprukkit.glossary.bee.BeeGlossaryScreen;
import dev.matswuuu.sprukkit.glossary.bee.BeeGlossaryManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.invoice.InvoiceManager;
import dev.matswuuu.sprukkit.invoice.InvoiceScreen;
import dev.matswuuu.sprukkit.utils.Utils;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HudManager implements InitializableManager {

    VerticalLayout layout = new VerticalLayout(5);
    BindManager bindManager;
    InvoiceManager invoiceManager;
    BeeGlossaryManager beeGlossaryManager;

    @NonFinal
    boolean hidden;

    @Override
    public void initialize() {
        createElement("beeswarm.hud.donate", "I", InvoiceScreen.key,
                (e) -> invoiceManager.open());
        createElement("beeswarm.hud.beeglossary", "U", BeeGlossaryScreen.key,
                (e) -> beeGlossaryManager.openGlossary());
        createElement("beeswarm.hud.hideplayers", "H", Keyboard.KEY_H, (e) -> {
            Text text = e.getElementById("description");
            hidden = !hidden;
            text.setValue(hidden ? "beeswarm.hud.showplayers" : "beeswarm.hud.hideplayers");

            Utils.sendCommand("hide");
        });

        layout.setPos(new V3(-10, -30)).setOriginAndAlign(Relative.BOTTOM_RIGHT);
        Overlay.add(layout);
    }

    private void createElement(String description, String keyName, int key,
                               Consumer<AbstractElement<?>> consumer) {
        val element = new HudElement(key, consumer, description, keyName);
        bindManager.add(element);
        layout.addChild(element);
    }

}
