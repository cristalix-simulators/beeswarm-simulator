package dev.matswuuu.beeswarm.mod.amulet.element.history;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.element.carved.button.DonateButton;
import dev.matswuuu.beeswarm.mod.event.element.donate.DonateConfirmEvent;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

public class RestorableAmuletElement extends VerticalLayout {

    public RestorableAmuletElement(Amulet amulet, int index, int price) {
        val itemRender = new ItemRender()
                .setItem(amulet.getItemStack())
                .setSize(new V3(92, 92))
                .setInteractive(false);

        val restoreButton = new DonateButton()
                .setPrice(price)
                .setConfirmationText(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_HISTORY_MODAL_CONFIRMATION, amulet.getLocalizedName()))
                .setSizeX(92);
        restoreButton.registerEvent(DonateConfirmEvent.class, event -> {
            ModTransferManager.get().send(MessageChannel.AMULET_RESTORE, index);
            Enginex.getCurrentScreen().close();
        });

        setInset(14);
        setSpacing(14);
        setSize(new V3(120, 120));
        setColor(Palette.GREY_DARK_62);
        addChild(itemRender, restoreButton);
        setInteractive(true);

        val tooltip = amulet.getTooltip();
        registerEvent(PreRenderEvent.class, event -> {
            if (tooltip != null && isHover) {
                tooltip.updateTooltipPosition(GLUtils.getMousePos());
            }
        });
    }

}
