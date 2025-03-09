package dev.matswuuu.beeswarm.mod.screen.glossary;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.BeeData;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.element.hud.bind.BottomRightBindElement;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.BeeGlossaryPage;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlossaryBeeManager implements Manager, BottomRightBind {

    @Getter
    OverlayBindElement element =
            new BottomRightBindElement(2, Keyboard.KEY_G, I18N.BEESWARM_HUD_GLOSSARY);

    DynamicElementService dynamicElementService;
    GlossaryScreen glossaryScreen = new GlossaryScreen(getKey());

    private void loadPage(AdvancedByteBuf data) {
        val index = data.readInt();
        glossaryScreen.getPages().get(index).load(data);
        glossaryScreen.move(index);
        glossaryScreen.open();
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.GLOSSARY_PAGE_LOAD,
                this::loadPage
        );
        modTransferManager.registerChannel(
                ModTransferChannel.GLOSSARY_BEE_LOAD,
                BeeData.class, beeData -> dynamicElementService.onUpdate(BeeGlossaryPage.ID, beeData)
        );
    }

    @Override
    public void initialize() {
        val beePage = new BeeGlossaryPage();
        glossaryScreen.addPage(beePage);
        dynamicElementService.addUpdatingElement(beePage);
        glossaryScreen.move(0);
    }

    @Override
    public void onPress() {
        CommandUtils.sendCommand("glossary", glossaryScreen.getCurrentIndex());
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        BottomRightBind.super.onKeyBindingChange(newKey);
        glossaryScreen.setKey(newKey);
    }

}
