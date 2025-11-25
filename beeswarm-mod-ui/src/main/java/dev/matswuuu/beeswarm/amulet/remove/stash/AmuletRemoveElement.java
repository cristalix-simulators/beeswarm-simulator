package dev.matswuuu.beeswarm.amulet.remove.stash;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.element.ConfirmationModal;
import dev.matswuuu.beeswarm.payload.amulet.remove.RemoveAmuletPayload;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;

public class AmuletRemoveElement extends VerticalLayout {

    public AmuletRemoveElement(Amulet currentAmulet,
                               ConfirmationModal confirmationModal) {
        val itemStack = ItemBuilder.builder(Item.of(currentAmulet.getItemId()))
                .tagInfo("beeswarm", currentAmulet.getName())
                .get();
        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(80, 80));

        val button = new Button("Удалить");
        button.registerEvent(ButtonLeftActionEvent.class, event -> {
            confirmationModal.open("Вы уверены, что хотите избавиться от своего амулета?", () -> {
                val payload = new RemoveAmuletPayload(currentAmulet.getType());
                MessageService.get().sendJson(MessageChannel.AMULET_REMOVE, payload);
                Enginex.getCurrentScreen().close();
            });
        });

        setInset(14);
        setSpacing(10);
        setColor(Palette.GRAY_DARK_62);
        setOriginAndAlign(Relative.CENTER);
        addChild(itemRender, button);
    }

}
