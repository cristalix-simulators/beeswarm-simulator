package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.message.LoggerUtils;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJelly;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJellyRollSettings;
import dev.matswuuu.simulator.element.amount.AmountInput;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.element.menu.AbstractModal;
import dev.matswuuu.simulator.i18n.SimulatorI18n;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.util.NumberUtils;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;
import lombok.Setter;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * Modal for spending royal jelly on the bee in a hive slot.
 *
 * <p>The player picks the rarity to stop at and the maximum amount of jelly to spend. The outcome
 * chances are resolved by the server every time either changes, so the client never mirrors the
 * roll math.
 *
 * <p>Usage: {@code menu.addModal(modal); modal.setRoyalJelly(slotId, jelly); modal.open();}
 */
public class RoyalJellyModal extends AbstractModal {

    private static final double X = 420;
    private static final double ROW_HEIGHT = 32;
    private static final String SPEND_ALL_LABEL = "Потратить всё";
    private static final double MIN_DISPLAYED_PERCENT = 0.0001;
    private static final DecimalFormat PERCENT_FORMAT =
            new DecimalFormat("#.####", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private final Container dropDownContainer;
    private final VerticalLayout probabilitiesLayout;
    private final Text expectedSpentText;
    private final Text loadingText;
    private final AmountInput amountInput;
    private final Button confirmButton;
    private final Button declineButton;

    private DropDownList rarityDropDown;
    /**
     * Rarities offered in the drop-down, in its order; {@code null} is the "spend all" option.
     */
    private final List<Rarity> stopRarities = new ArrayList<>();
    private Rarity requiredRarity;

    @Getter
    private int slotId;
    @Getter
    private RoyalJelly royalJelly;
    private int previewGeneration;
    private boolean previewValid;

    /**
     * Runs after the roll request is sent. The server reopens the hive slot menu with the updated bee.
     */
    @Setter
    private Runnable onConfirm = () -> {};

    public RoyalJellyModal() {
        this.dropDownContainer = new Container()
                .setSize(new V3(X, 38));

        this.probabilitiesLayout = new VerticalLayout();
        Mask probabilitiesMask = new Mask()
                .setOutlineColor(AbstractMenu.outlineColor(AbstractMenu.BACKGROUND_COLOR))
                .addChild(probabilitiesLayout);
        probabilitiesLayout.registerEvent(LayoutRescaleEvent.class,
                event -> probabilitiesMask.setSize(probabilitiesLayout.getSize()));
        this.expectedSpentText = new Text();
        this.loadingText = new Text("")
                .setScale(2)
                .setOriginAndAlign(Relative.CENTER);
        VerticalLayout previewLayout = new VerticalLayout()
                .setSpacing(10)
                .addChild(probabilitiesMask, expectedSpentText);
        Container previewContainer = new Container()
                .setSize(new V3(X, ROW_HEIGHT))
                .addChild(previewLayout, loadingText);
        previewLayout.registerEvent(LayoutRescaleEvent.class, event ->
                previewContainer.setSize(new V3(X, Math.max(ROW_HEIGHT, previewLayout.getSizeY()))));
        setPreviewLoading(true);

        this.amountInput = new AmountInput();
        amountInput.setSize(new V3(X, 38));
        amountInput.setChangeListener(amount -> {
            if (royalJelly != null) {
                requestPreview();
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
                .addChild(
                        AbstractMenu.getBlock("Остановиться на редкости", X, dropDownContainer),
                        AbstractMenu.getBlock("Шансы", X, previewContainer),
                        AbstractMenu.getBlock("Количество", X, amountInput),
                        buttonsLayout
                );
        root.addChild(layout);
        setHeader("Королевское желе");
    }

    @Override
    protected void setHeader(String title) {
        super.setHeader(title);
        header.setSizeX(X + 14 * 2);
    }

    public void setRoyalJelly(int slotId, RoyalJelly royalJelly) {
        this.slotId = slotId;
        // Cleared while the inputs are reset so their listeners do not request a preview; open() does that
        this.royalJelly = null;
        amountInput.setMin(new BigNumber(1));
        amountInput.setMax(royalJelly.getQuantity().floor());
        amountInput.setAmount(new BigNumber(1));
        setStopRarities(royalJelly.getProbabilities());
        this.royalJelly = royalJelly;

        setHeader(royalJelly.getDisplayNameColor() + royalJelly.getDisplayName());
    }

    /**
     * Rebuilds the drop-down from the jelly's rarities. The lowest one is left out, since stopping
     * at it always spends a single jelly, and "spend all" goes last.
     */
    private void setStopRarities(Map<Rarity, Double> probabilities) {
        stopRarities.clear();
        TreeSet<Rarity> rarities = new TreeSet<>(probabilities.keySet());
        if (!rarities.isEmpty()) {
            rarities.pollFirst();
        }
        stopRarities.addAll(rarities);
        stopRarities.add(null);

        String[] labels = new String[stopRarities.size()];
        for (int i = 0; i < labels.length; i++) {
            Rarity rarity = stopRarities.get(i);
            labels[i] = rarity == null ? SPEND_ALL_LABEL : rarity.getDisplayName();
        }

        if (rarityDropDown != null) {
            dropDownContainer.removeChild(rarityDropDown);
        }
        this.rarityDropDown = new DropDownList(labels)
                .setSize(new V3(X, 38));
        this.requiredRarity = stopRarities.get(0);
        rarityDropDown.setSelected(0, false);
        rarityDropDown.registerEvent(DropDownListSelectEvent.class, event -> {
            Rarity selected = stopRarities.get(event.getIndex());
            if (selected == requiredRarity) return;

            this.requiredRarity = selected;
            if (royalJelly != null) {
                requestPreview();
            }
        });
        dropDownContainer.addChild(rarityDropDown);
    }

    @Override
    public void open() {
        confirmButton.setActiveInstant(true);
        declineButton.setActiveInstant(true);
        super.open();
        requestPreview();
    }

    private RoyalJellyRollSettings getSettings() {
        return new RoyalJellyRollSettings(requiredRarity);
    }

    private void requestPreview() {
        this.previewValid = false;
        int generation = ++previewGeneration;
        updateConfirmButton();
        setPreviewLoading(true);

        MessageService.get().sendAndAwait(
                RoyalJellyPreviewPayload.REQUEST_CHANNEL,
                new RoyalJellyPreviewPayload(slotId, royalJelly.getName(), amountInput.getAmount(), getSettings()),
                RoyalJellyPreviewPayload.RESPONSE_CHANNEL,
                RoyalJellyPreviewPayload.class
        ).whenComplete((response, throwable) -> {
            if (generation != previewGeneration) return;

            setPreviewLoading(false);
            if (throwable != null) {
                getMenu().raiseError(SimulatorI18n.COMMON_UNEXPECTED_ERROR);
                LoggerUtils.error("Unexpected error while loading royal jelly preview", throwable);
                return;
            }

            this.previewValid = true;
            setProbabilities(response.getProbabilities());
            expectedSpentText.setValue(String.format("Ожидаемый расход §a~%s",
                    NumberUtils.prettyFormat(response.getExpectedSpent())));
            updateConfirmButton();
        });
    }

    private void setProbabilities(Map<Rarity, Double> probabilities) {
        probabilitiesLayout.clearChildren();
        if (probabilities == null) return;

        // Highest rarity first: that is what the player is rolling for
        List<Rarity> rarities = new ArrayList<>(new TreeSet<>(probabilities.keySet()).descendingSet());
        for (Rarity rarity : rarities) {
            addProbabilityRow(rarity, probabilities.get(rarity));
        }
    }

    private void addProbabilityRow(Rarity rarity, Double probability) {
        int index = probabilitiesLayout.getChildCount();

        Text keyText = new Text(rarity.getColoredDisplayName())
                .setPos(new V3(8, 0))
                .setOriginAndAlign(Relative.LEFT);
        Text valueText = new Text(formatPercent(probability == null ? 0 : probability))
                .setPos(new V3(-8, 0))
                .setOriginAndAlign(Relative.RIGHT);
        Rectangle row = new Rectangle()
                .setSize(new V3(X, ROW_HEIGHT))
                .setColor(index % 2 == 0 ? AbstractMenu.ROW_BACKGROUND : AbstractMenu.ROW_BACKGROUND_ALTERNATE)
                .addChild(keyText, valueText);
        probabilitiesLayout.addChild(row);
    }

    private static String formatPercent(double probability) {
        double percent = probability * 100;
        if (percent > 0 && percent < MIN_DISPLAYED_PERCENT) {
            return "<" + PERCENT_FORMAT.format(MIN_DISPLAYED_PERCENT) + "%";
        }
        return PERCENT_FORMAT.format(percent) + "%";
    }

    private void setPreviewLoading(boolean loading) {
        loadingText.setEnabled(loading);
        probabilitiesLayout.setEnabled(!loading);
        expectedSpentText.setEnabled(!loading);
    }

    private void updateConfirmButton() {
        confirmButton.setActiveInstant(previewValid);
    }

    private void confirm() {
        if (royalJelly == null || !previewValid) return;

        MessageService.get().sendJson(RollRoyalJellyPayload.CHANNEL,
                new RollRoyalJellyPayload(slotId, royalJelly.getName(), amountInput.getAmount(), getSettings()));
        onConfirm.run();
        close();
    }

}
