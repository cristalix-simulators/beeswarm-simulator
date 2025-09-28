package dev.matswuuu.beeswarm.element;

import dev.matswuuu.beeswarm.I18N;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.MaterialButton;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class ConfirmationModal extends GuiModal {

    Text textElement;
    AbstractElement<?> confirmButton;
    AbstractElement<?> cancelButton;
    AbstractLayout<?> rootElement;

    @NonFinal
    Runnable onAccept;

    public ConfirmationModal(AbstractGuiScreen screen) {
        textElement = new Text()
                .setAutoSkip(300)
                .setSize(new V3(350, 94))
                .setPos(new V3(0, 8))
                .setOriginAndAlign(Relative.TOP);
        confirmButton = getConfirmButton();
        cancelButton = getCancelButton();

        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(confirmButton, cancelButton);

        rootElement = new VerticalLayout()
                .setSpacing(28)
                .setInset(14)
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(textElement, buttonLayout);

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

    protected AbstractElement<?> getConfirmButton() {
        val confirmButton = new MaterialButton(I18N.BEESWARM_UTIL_YES_FIRST_CAPITAL_LETTER, ButtonColor.GREEN)
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        confirmButton.registerEvent(ButtonActionEvent.class, event -> {
            close();
            onAccept.run();
        });
        return confirmButton;
    }

    protected AbstractElement<?> getCancelButton() {
        val cancelButton = new MaterialButton(I18N.BEESWARM_UTIL_NO_FIRST_CAPITAL_LETTER, ButtonColor.RED)
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        cancelButton.registerEvent(ButtonActionEvent.class, event -> close());
        return cancelButton;
    }

    public void open(String text, Runnable onAccept) {
        val clientApi = Enginex.getClientApi();
        text = clientApi.languageManager().getCurrentLocale().formatMessage(text);
        text = String.join("\n", clientApi.fontRenderer().listFormattedStringToWidth(text, 150));
        textElement.setValue(text);

        val buttonSize = new V3(textElement.getSize().getX() / 2, 38);
        confirmButton.setSize(buttonSize);
        cancelButton.setSize(buttonSize);

        this.onAccept = onAccept;
        super.open();
    }

}