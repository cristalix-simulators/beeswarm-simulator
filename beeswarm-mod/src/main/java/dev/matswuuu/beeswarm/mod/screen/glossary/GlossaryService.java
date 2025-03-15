package dev.matswuuu.beeswarm.mod.screen.glossary;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.hud.bind.BottomRightBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlossaryService implements Manager, BottomRightBind {

    @Getter
    OverlayBindElement element =
            new BottomRightBindElement(2, Keyboard.KEY_G, I18N.BEESWARM_HUD_GLOSSARY);
    GlossaryScreen glossaryScreen = new GlossaryScreen(getKey());

    DynamicElementService dynamicElementService;

    @Override
    public void onPress() {
        val index = glossaryScreen.getCurrentIndex();
        val page = glossaryScreen.getPages().get(index);
        page.load();
        glossaryScreen.move(index);
        glossaryScreen.open();
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        BottomRightBind.super.onKeyBindingChange(newKey);
        glossaryScreen.setKey(newKey);
    }

    public void addPage(AbstractGlossaryPage<?> page) {
        glossaryScreen.addPage(page);
        page.setScreen(glossaryScreen);
        if (page instanceof UpdatingElement<?>) {
            dynamicElementService.addUpdatingElement((UpdatingElement<?>) page);
        }
        glossaryScreen.move(0);
    }

}
