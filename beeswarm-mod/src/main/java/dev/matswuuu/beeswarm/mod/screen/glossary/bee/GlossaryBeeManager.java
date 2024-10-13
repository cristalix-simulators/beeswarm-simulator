package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.glossary.bee.BeeAbilityElementReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.glossary.bee.BeeElementReader;
import dev.matswuuu.beeswarm.mod.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.hud.bind.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.hud.bind.bottomright.BottomRightBindElement;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.json.JsonContext;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlossaryBeeManager implements Manager, BottomRightBind {

    @Getter
    OverlayBindElement element =
            new BottomRightBindElement(1, Keyboard.KEY_G, "beeswarm.hud.glossary-bee");

    JsonContext context = Enginex.getJsonSerializer().createEmptyContext();
    GlossaryBeeScreen glossaryScreen = new GlossaryBeeScreen(getKey());

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.GLOSSARY_BEE_LOAD,
                GlossaryBeeElement.class, this::load
        );
    }

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(
                new BeeElementReader(this),
                new BeeAbilityElementReader()
        );
    }

    @Override
    public void initialize() {
        context.addComponent(GlossaryBeeElement.COMPONENT_ID, new GlossaryBeeElement());
        context.addComponent(GlossaryBeeAbilityPanel.COMPONENT_ID, new GlossaryBeeAbilityPanel());
        context.addComponent(GlossaryBeeGiftedBonusElement.COMPONENT_ID, new GlossaryBeeGiftedBonusElement());
    }

    private void load(Collection<GlossaryBeeElement> elements) {
        for (val bee : elements)
            glossaryScreen.addBee(bee);
        glossaryScreen.open();
    }

    @Override
    public void onPress() {
        if (glossaryScreen.isLoaded()) glossaryScreen.open();
        else CommandUtils.sendCommand("glossary-bee");
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        BottomRightBind.super.onKeyBindingChange(newKey);
        glossaryScreen.setKey(newKey);
    }

}
