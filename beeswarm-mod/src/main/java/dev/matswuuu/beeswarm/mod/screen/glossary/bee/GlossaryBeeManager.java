package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.hud.bind.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.hud.bind.bottomright.BottomRightBindElement;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.json.JsonContext;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlossaryBeeManager implements Manager, BottomRightBind {

    @Getter
    OverlayBindElement element =
            new BottomRightBindElement(1, Keyboard.KEY_G, "beeswarm.hud.glossary-bee");

    JsonContext context = Enginex.getJsonSerializer().createEmptyContext();

    @NonFinal
    GlossaryBeeScreen glossaryScreen;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                ModTransferChannel.GLOSSARY_BEE_LOAD,
                GlossaryBeeElement.class, this::load
        );
    }

    @Override
    public void initialize() {
        context.addComponent(GlossaryBeeElement.COMPONENT_ID, new GlossaryBeeElement());
        context.addComponent(GlossaryBeeAbilityElement.COMPONENT_ID, new GlossaryBeeAbilityElement());
        context.addComponent(GlossaryBeeGiftedBonusElement.COMPONENT_ID, new GlossaryBeeGiftedBonusElement());
    }

    private void load(Collection<GlossaryBeeElement> elements) {
        glossaryScreen = new GlossaryBeeScreen(getKey());
        glossaryScreen.addChild(ElementUtil.collectionToArray(elements)).open();
    }

    @Override
    public void onPress() {
        if (glossaryScreen != null) glossaryScreen.open();
        else CommandUtils.sendCommand("glossary-bee");
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        BottomRightBind.super.onKeyBindingChange(newKey);
        glossaryScreen.setKey(newKey);
    }

}
