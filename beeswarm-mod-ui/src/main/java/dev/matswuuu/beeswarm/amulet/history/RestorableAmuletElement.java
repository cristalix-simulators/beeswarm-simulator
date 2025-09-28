package dev.matswuuu.beeswarm.amulet.history;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.element.ConfirmationModal;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.payload.amulet.history.RestoreAmuletPayload;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.button.PriceButton;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.util.stream.Collectors;

public class RestorableAmuletElement extends VerticalLayout {

    public RestorableAmuletElement(Amulet amulet, int index,
                                   ConfirmationModal confirmationModal,
                                   int price, double discount) {
        val name = amulet.getName();
        val itemStack = ItemBuilder.builder(Item.of(amulet.getItemId()))
                .tagInfo("beeswarm", name)
                .get();
        val itemRender = new ItemRender()
                .setItem(itemStack)
                .setSize(new V3(92, 92))
                .setInteractive(false);

        val restoreButton = new Button()
                .setSize(new V3(92, 38));

        if (discount <= 0) {
            restoreButton.setText(price + " \uE03B");
        } else {
            val finalPrice = price - price * discount / 100;
            val text = String.format("§7§m%s§r %s\uE03B", price, finalPrice);
            restoreButton.setText(text);
        }

        restoreButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            confirmationModal.open(
                    I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_HISTORY_MODAL_CONFIRMATION, amulet.getLocalizedName()),
                    () -> {
                        val payload = new RestoreAmuletPayload(index);
                        MessageService.get().sendJson(MessageChannel.AMULET_RESTORE, payload);
                        Enginex.getCurrentScreen().close();
                    }
            );
        });

        setInset(14);
        setSpacing(14);
        setSize(new V3(120, 120));
        setColor(Palette.GREY_DARK_62);
        addChild(itemRender, restoreButton);
        setInteractive(true);

        val characteristics = amulet.getStats().values().stream()
                .map(Stat::getI18n)
                .collect(Collectors.toList());
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ItemTooltip.update(amulet.getLocalizedName(), characteristics, amulet.getDescription());
            }
        });
    }

}
