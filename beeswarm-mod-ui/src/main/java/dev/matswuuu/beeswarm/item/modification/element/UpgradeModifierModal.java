package dev.matswuuu.beeswarm.item.modification.element;

import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.math.Relative;
import lombok.val;

public class UpgradeModifierModal extends GuiModal {

    public UpgradeModifierModal(AbstractGuiScreen screen) {
        val rootElement = new HorizontalLayout()
                .setSpacing(28)
                .setOriginAndAlign(Relative.CENTER);
        addChild(rootElement);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (1 - 0.5 * progress)));
    }

    private double getScaleModal(AbstractGuiScreen screen) {
        return screen instanceof GuiScreenResize ? ((GuiScreenResize<?>) screen).getScaleModal() : 1;
    }

}
