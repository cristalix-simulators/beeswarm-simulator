package dev.matswuuu.beeswarm.mod.glossary;

import dev.matswuuu.beeswarm.Binds;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.beeswarm.mod.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.glossary.page.GlossaryPageProvider;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.util.CommandUtils;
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
public class GlossaryService implements Manager {

    GlossaryScreen glossaryScreen = new GlossaryScreen();

    BeanInjector beanInjector;
    ByteBufHandlerService byteBufHandlerService;
    DynamicElementService dynamicElementService;

    @Override
    public void initialize() {
        for (val provider : beanInjector.getAll(GlossaryPageProvider.class)) {
            addPage(provider.getPage());
        }

        CommandUtils.registerCommand("glossary", args -> glossaryScreen.open());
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
