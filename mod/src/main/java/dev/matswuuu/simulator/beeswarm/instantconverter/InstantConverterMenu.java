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
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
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

    private static final double X = 450;

    private final Text pollenText;
    private final Text honeyText;
    private final Text bonusText;
    private final ResourceLayout priceLayout;
    private final Container priceContainer;
    private final Text statusText;
    private final Container statusContainer;
    private final Button confirmButton;

    private String itemName;
    private boolean canConvert;

    public InstantConverterMenu() {
        this.pollenText = new Text()
                .setScale(2)
                .setTooltip("Пыльца");
        Text arrowText = new Text("\uE430")
                .setScale(3);
        this.honeyText = new Text()
                .setScale(2)
                .setTooltip("Мед");
        HorizontalLayout conversionLayout = new HorizontalLayout()
                .setSpacing(18)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(pollenText, arrowText, honeyText);
        Container conversionLineContainer = new Container()
                .setSize(new V3(X, conversionLayout.getSizeY()))
                .addChild(conversionLayout);

        this.bonusText = new Text()
                .setOriginAndAlign(Relative.CENTER);
        Container bonusContainer = new Container()
                .setSize(new V3(X, 16))
                .addChild(bonusText);

        AbstractElement<?> conversionBlock = new VerticalLayout()
                .setSpacing(14)
                .addChild(conversionLineContainer, bonusContainer);

        this.priceLayout = new ResourceLayout();
        priceLayout.setOriginAndAlign(Relative.CENTER);
        this.priceContainer = new Container()
                .setSize(new V3(X, 32))
                .addChild(priceLayout);
        AbstractElement<?> priceBlock = AbstractMenu.getBlock("Стоимость", X, priceContainer);

        this.statusText = new Text()
                .setClientAutoSkip((X - 28 )/ 2);
        this.statusContainer = new Container()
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

        BigNumber pollen = payload.getPollen();
        BigNumber honey = payload.getHoney();
        pollenText.setValue(pollen.getFormatted() + " \uE3C7");
        honeyText.setValue("§6" + honey.getFormatted() + " §r\uE32C");
        bonusText.setValue(String.format("§7Дополнительный мед §a%s%%",
                NumberUtils.formatPercent(payload.getBonusHoneyPercent())));

        List<GameObject> price = payload.getPrice();
        List<GameObject> balance = payload.getBalance();
        priceLayout.setResources(InstantConverterMenu.<InstantConverter>countables(price),
                InstantConverterMenu.<InstantConverter>countables(balance));

        boolean hasPollen = pollen.greaterThan(BigNumber.ZERO);
        long cooldownLeftMillis = payload.getCooldownLeftMillis();
        boolean canAfford = canAfford(price, balance);
        this.canConvert = hasPollen && cooldownLeftMillis <= 0 && canAfford;

        if (cooldownLeftMillis > 0) {
            statusText.setValue(String.format("§cПерезарядка: %s",
                    TimeUtils.formatDuration(TimeUnit.MILLISECONDS, cooldownLeftMillis)));
        } else if (!hasPollen) {
            statusText.setValue("§cВ вашем рюкзаке нет пыльцы для конвертации!");
        } else if (!canAfford) {
            statusText.setValue("§cНедостаточно ресурсов!");
        }

        statusContainer.setEnabled(cooldownLeftMillis > 0 || !hasPollen);
        confirmButton.setActiveInstant(canConvert);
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
