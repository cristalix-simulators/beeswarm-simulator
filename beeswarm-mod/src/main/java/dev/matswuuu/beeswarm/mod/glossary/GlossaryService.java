package dev.matswuuu.beeswarm.mod.glossary;

import dev.matswuuu.beeswarm.Binds;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.hud.bind.BottomRightBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.glossary.page.GlossaryPageProvider;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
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

    BeanInjector beanInjector;
    ByteBufHandlerService byteBufHandlerService;
    DynamicElementService dynamicElementService;

    @Override
    public void initialize() {
        for (val provider : beanInjector.getAll(GlossaryPageProvider.class)) {
            addPage(provider.getPage());
        }
    }

    @Override
    public String getId() {
        return Binds.OPEN_GLOSSARY;
    }

    @Override
    public void onPress() {
        glossaryScreen.open();
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        BottomRightBind.super.onKeyBindingChange(newKey);
        glossaryScreen.setKey(newKey);
    }

    public void addPage(AbstractGlossaryPage page) {
        glossaryScreen.addPage(page);

        if (page instanceof UpdatingElement<?>) {
            dynamicElementService.addUpdatingElement((UpdatingElement<?>) page);
        }

        glossaryScreen.move(0);
    }

    public void preload(String pageName, AdvancedByteBuf data) {
        val context = byteBufHandlerService.getReadContext();
        val page = glossaryScreen.getPage(pageName);
        page.preload(context, data);
        page.setPreloaded(true);
        glossaryScreen.openPage(page);
    }

    public void load(String pageName, String key, AdvancedByteBuf data) {
        val context = byteBufHandlerService.getReadContext();
        val page = glossaryScreen.getPage(pageName);
        page.load(context, key, data);
        page.getLoadedMap().replace(key, true);
        page.trySelect(key);
    }

}
