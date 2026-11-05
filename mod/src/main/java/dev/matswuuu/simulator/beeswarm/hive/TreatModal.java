package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.message.LoggerUtils;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.element.amount.AmountInput;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.element.menu.AbstractModal;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;
import lombok.Setter;

/**
 * Modal for feeding treats to the bee in a hive slot.
 *
 * <p>The xp and level preview is resolved by the server every time the amount changes,
 * so the client never computes bee levels itself.
 *
 * <p>Usage: {@code menu.addModal(modal); modal.setTreat(slotId, treat); modal.open();}
 */
public class TreatModal extends AbstractModal {

    private static final double X = 420;

    private final Text xpPerTreatText;
    private final Text xpText;
    private final Text levelText;
    private final Text loadingText;
    private final AmountInput amountInput;
    private final Button confirmButton;
    private final Button declineButton;

    @Getter
    private int slotId;
    @Getter
    private Treat treat;
    private BigNumber previewedAmount;
    private int previewGeneration;
    private boolean previewValid;

    /**
     * Runs after the feed request is sent. The server reopens the hive slot menu with the updated bee.
     */
    @Setter
    private Runnable onConfirm = () -> {};

    public TreatModal() {
        this.xpPerTreatText = new Text();
        this.xpText = new Text();
        this.levelText = new Text();
        this.loadingText = new Text("\uF03A")
                .setScale(2)
                .setOriginAndAlign(Relative.CENTER);
        VerticalLayout textLayout = new VerticalLayout()
                .setSpacing(10)
                .addChild(xpPerTreatText, xpText, levelText);
        Container textContainer = new Container()
                .setSize(new V3(X, loadingText.getSizeY() * 3 + 10 * 2))
                .addChild(textLayout, loadingText);
        setPreviewLoading(true);

        this.amountInput = new AmountInput();
        amountInput.setSize(new V3(X, 38));
        amountInput.setChangeListener(amount -> {
            if (treat != null && !amount.equals(previewedAmount)) {
                requestPreview(amount);
            }
        });

        V3 buttonSize = new V3((X - 10) / 2, 38);
        this.confirmButton = new Button("Подтвердить")
                .setButtonColor(AbstractMenu.SUCCESS_BUTTON)
                .setSize(buttonSize);
        this.declineButton = new Button("Отмена")
                .setButtonColor(AbstractMenu.DANGER_BUTTON)
                .setSize(buttonSize);
        confirmButton.registerEvent(ButtonLeftActionEvent.class, event -> confirm());
        declineButton.registerEvent(ButtonLeftActionEvent.class, event -> close());

        HorizontalLayout buttonsLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(confirmButton, declineButton);

        VerticalLayout layout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .addChild(textContainer, amountInput, buttonsLayout);
        root.addChild(layout);
        setHeader("Угощение");
    }

    @Override
    protected void setHeader(String title) {
        super.setHeader(title);
        header.setSizeX(X + 14 * 2);
    }

    public void setTreat(int slotId, Treat treat) {
        this.slotId = slotId;
        // Cleared while the input is reset so its change listener does not request a preview; open() does that
        this.treat = null;
        amountInput.setMin(new BigNumber(1));
        amountInput.setMax(treat.getQuantity().floor());
        amountInput.setAmount(new BigNumber(1));
        this.treat = treat;

        xpPerTreatText.setValue(String.format("Опыт за угощение §a+%s", treat.getXp().getFormatted()));
        setHeader(treat.getDisplayName());
    }

    @Override
    public void open() {
        confirmButton.setActiveInstant(true);
        declineButton.setActiveInstant(true);
        super.open();
        requestPreview(amountInput.getAmount());
    }

    private void requestPreview(BigNumber amount) {
        this.previewedAmount = amount;
        this.previewValid = false;
        int generation = ++previewGeneration;
        updateConfirmButton();
        setPreviewLoading(true);

        MessageService.get().sendAndAwait(
                TreatPreviewPayload.REQUEST_CHANNEL,
                new TreatPreviewPayload(slotId, treat.getName(), amount),
                TreatPreviewPayload.RESPONSE_CHANNEL,
                TreatPreviewPayload.class
        ).whenComplete((response, throwable) -> {
            if (generation != previewGeneration) return;

            setPreviewLoading(false);
            if (throwable != null) {
                getMenu().raiseError(SimulatorI18n.COMMON_UNEXPECTED_ERROR);
                LoggerUtils.error("Unexpected error while loading treat preview", throwable);
                return;
            }

            this.previewValid = true;
            xpText.setValue(String.format("Опыт §7%s §r\uE430 §a%s",
                    response.getXp().getFormatted(),
                    response.getNewXp().getFormatted()
            ));
            levelText.setValue(String.format("Уровень §7%s §r\uE430 §a%s",
                    response.getLevel(),
                    response.getNewLevel()
            ));
            updateConfirmButton();
        });
    }

    private void setPreviewLoading(boolean loading) {
        loadingText.setEnabled(loading);
        xpPerTreatText.setEnabled(!loading);
        xpText.setEnabled(!loading);
        levelText.setEnabled(!loading);
    }

    private void updateConfirmButton() {
        confirmButton.setActiveInstant(previewValid);
    }

    private void confirm() {
        if (treat == null || !previewValid) return;

        MessageService.get().sendJson(FeedTreatPayload.CHANNEL,
                new FeedTreatPayload(slotId, treat.getName(), amountInput.getAmount()));
        onConfirm.run();
        close();
    }

}
