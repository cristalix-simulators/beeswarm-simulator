package dev.matswuuu.beeswarm.mod.screen.glossary.bee;

import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.json.JsonContext;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeGlossaryManager implements Manager {

    JsonContext context = Enginex.getJsonSerializer().createEmptyContext();

    @NonFinal
    GuiScreen guiScreen;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel();
    }

    @Override
    public void initialize() {
        context.addComponent(GlossaryBeeElement.COMPONENT_ID, new GlossaryBeeElement());
        context.addComponent(GlossaryBeeAbilityElement.COMPONENT_ID, new GlossaryBeeAbilityElement());
        context.addComponent(GlossaryBeeGiftedBonusElement.COMPONENT_ID, new GlossaryBeeGiftedBonusElement());
    }

    private void load(Collection<GlossaryBeeElement> elements) {

    }

}
