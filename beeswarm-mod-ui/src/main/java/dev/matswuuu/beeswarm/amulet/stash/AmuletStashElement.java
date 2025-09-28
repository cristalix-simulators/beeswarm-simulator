package dev.matswuuu.beeswarm.amulet.stash;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.element.ConfirmationModal;
import dev.matswuuu.beeswarm.payload.amulet.stash.ChangeAmuletPayload;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.val;

public class AmuletStashElement extends VerticalLayout {

    public AmuletStashElement(Amulet currentAmulet, Amulet stashAmulet,
                              AmuletSelectionModal amuletSelectionModal) {
        val itemStack = ItemBuilder.builder(Item.of(stashAmulet.getItemId()))
                .tagInfo("beeswarm", stashAmulet.getName())
                .get();
        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(80, 80));

        val button = new Button(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_STASH_CHANGE);
        button.registerEvent(ButtonLeftActionEvent.class, event ->
                amuletSelectionModal.open(currentAmulet, stashAmulet));

        setInset(14);
        setSpacing(10);
        setColor(Palette.GRAY_DARK_62);
        setOriginAndAlign(Relative.CENTER);
        addChild(itemRender, button);
    }

}
