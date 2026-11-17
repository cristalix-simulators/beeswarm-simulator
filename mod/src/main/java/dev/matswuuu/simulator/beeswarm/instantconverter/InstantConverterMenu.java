package dev.matswuuu.simulator.beeswarm.instantconverter;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.element.ResourceLayout;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.NumberUtils;
import dev.matswuuu.simulator.util.TimeUtils;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Previews converting all the pollen in the bag into honey at once: the pollen taken, the honey made,
 * the bonus honey percent and the price. Opened by the server both at a converter zone and when an
 * instant converter item is used.
 *
 * <p>The preview is informational only: confirming sends {@link InstantConvertPayload}, and the
 * server converts the bag as it is when the payload arrives.
 */
public class InstantConverterMenu extends AbstractMenu {

    private static final double X = 420;

    private final VerticalLayout conversionLayout;
    private final ResourceLayout priceLayout;
    private final Text freeText;
    private final Container priceContainer;
    private final Text statusText;
    private final Button confirmButton;

    private String itemName;
    private boolean canConvert;

    public InstantConverterMenu() {
        this.conversionLayout = new VerticalLayout();
        Mask conversionMask = new Mask()
                .setOutlineColor(AbstractMenu.outlineColor(AbstractMenu.BACKGROUND_COLOR))
                .addChild(conversionLayout);
        conversionLayout.registerEvent(LayoutRescaleEvent.class,
                event -> conversionMask.setSize(conversionLayout.getSize()));
        AbstractElement<?> conversionBlock = AbstractMenu.getBlock("Конвертация", X, conversionMask);

        this.priceLayout = new ResourceLayout();
        priceLayout.setOriginAndAlign(Relative.CENTER);
        this.freeText = new Text("§aБесплатно")
                .setOriginAndAlign(Relative.CENTER);
        this.priceContainer = new Container()
                .setSize(new V3(X, 32))
                .addChild(priceLayout, freeText);
        AbstractElement<?> priceBlock = AbstractMenu.getBlock("Стоимость", X, priceContainer);

        this.statusText = new Text()
                .setOriginAndAlign(Relative.CENTER);
        Container statusContainer = new Container()
                .setSize(new V3(X, 16))
                .addChild(statusText);

        V3 buttonSize = new V3((X - 10) / 2, 38);
        this.confirmButton = new Button("Конвертировать")
                .setButtonColor(AbstractMenu.SUCCESS_BUTTON)
                .setSize(buttonSize);
        Button declineButton = new Button("Отмена")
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
                .addChild(conversionBlock, priceBlock, statusContainer, buttonsLayout);
        getRootElement().addChild(layout);
        setHeader("Мгновенный конвертер");
    }

    public void setConversion(OpenInstantConverterMenuPayload payload) {
        this.itemName = payload.getItemName();

        BigNumber pollen = payload.getPollen() == null ? BigNumber.ZERO : payload.getPollen();
        BigNumber honey = payload.getHoney() == null ? BigNumber.ZERO : payload.getHoney();
        conversionLayout.clearChildren();
        addRow(" Пыльца", pollen.getFormatted());
        addRow(" Мёд", String.format("§a+%s", honey.getFormatted()));
        addRow(" Бонус мёда", String.format("§e+%s%%", NumberUtils.formatPercent(payload.getBonusHoneyPercent())));

        List<GameObject> price = payload.getPrice() == null ? Collections.<GameObject>emptyList() : payload.getPrice();
        List<GameObject> balance = payload.getBalance() == null ? Collections.<GameObject>emptyList() : payload.getBalance();
        boolean free = price.isEmpty();
        priceLayout.setEnabled(!free);
        freeText.setEnabled(free);
        priceLayout.setResources(InstantConverterMenu.<InstantConverter>countables(price),
                InstantConverterMenu.<InstantConverter>countables(balance));

        boolean hasPollen = pollen.greaterThan(BigNumber.ZERO);
        long cooldownLeftMillis = payload.getCooldownLeftMillis();
        if (cooldownLeftMillis > 0) {
            statusText.setValue(String.format("§cПерезарядка: §f%s",
                    TimeUtils.formatDuration(TimeUnit.MILLISECONDS, cooldownLeftMillis)));
        } else if (!hasPollen) {
            statusText.setValue("§cВ вашем рюкзаке нет пыльцы для конвертации!");
        }
        statusText.setEnabled(cooldownLeftMillis > 0 || !hasPollen);
        this.canConvert = hasPollen && cooldownLeftMillis <= 0 && canAfford(price, balance);
        confirmButton.setActiveInstant(canConvert);
    }

    private void addRow(String displayName, String displayValue) {
        int index = conversionLayout.getChildCount();

        Text keyText = new Text(displayName)
                .setPos(new V3(8, 0))
                .setOriginAndAlign(Relative.LEFT);
        Text valueText = new Text(displayValue)
                .setPos(new V3(-8, 0))
                .setOriginAndAlign(Relative.RIGHT);
        Rectangle row = new Rectangle()
                .setSize(new V3(X, 32))
                .setColor(index % 2 == 0 ? AbstractMenu.ROW_BACKGROUND : AbstractMenu.ROW_BACKGROUND_ALTERNATE)
                .addChild(keyText, valueText);
        conversionLayout.addChild(row);
    }

    private void confirm() {
        if (!canConvert) return;

        MessageService.get().sendJson(InstantConvertPayload.CHANNEL, new InstantConvertPayload(itemName));
        close();
    }

    private static boolean canAfford(List<GameObject> price, List<GameObject> balance) {
        for (GameObject required : price) {
            BigNumber requiredQuantity = ((CountableItem) required).getQuantity();
            boolean enough = false;
            for (GameObject owned : balance) {
                if (owned.getName().equals(required.getName())) {
                    enough = ((CountableItem) owned).getQuantity().greaterThanOrEqual(requiredQuantity);
                    break;
                }
            }
            if (!enough) return false;
        }
        return true;
    }

    /**
     * The payload's items are all countable; the element type only satisfies {@link ResourceLayout}'s bounds.
     */
    @SuppressWarnings("unchecked")
    private static <T extends GameObject & CountableItem> List<T> countables(List<GameObject> items) {
        return (List<T>) (List<?>) items;
    }

}
