package dev.matswuuu.beeswarm.mod.amulet.element.upgrade;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.text.DecimalFormat;
import java.util.Collection;
import java.util.Map;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.MaterialButton;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Container;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UpgradeAmuletScreen extends AnimatedGuiScreen<AbstractElement<?>>
        implements UpdatingElement<Amulet> {

    public static final String ID = "amulet-upgrade-screen";

    Map<String, Long> items;
    AbstractLayout<?> rootLayout;

    public UpgradeAmuletScreen(Map<String, Long> items,
                               Collection<Amulet> amulets) {
        this.items = items;

        val titleText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_UPGRADE_TITLE)
                .setPos(new V3(0, -28));
        rootLayout = new HorizontalLayout()
                .setSpacing(28);

        val amuletsLayout = new HorizontalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GREY_DARK_62)
                .setPos(new V3(0, 48))
                .setOrigin(Relative.TOP )
                .setAlign(Relative.BOTTOM)
                .setEnabled(amulets.size() > 1);
        for (var amulet : amulets) {
            val itemRender = new ItemRender()
                    .setItem(amulet.getItemStack())
                    .setSize(new V3(48, 48))
                    .setOriginAndAlign(Relative.CENTER);
            val tooltipData = TooltipData.builder()
                    .title(amulet.getLocalizedName())
                    .linesArray(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_UPGRADE_SWITCH_AMULET)
                    .build();
            val button = new Button()
                    .setButtonColor(ButtonColor.GREY_62)
                    .setSize(new V3(64, 64))
                    .addChild(itemRender)
                    .setTooltip(tooltipData);

            button.registerEvent(ButtonLeftActionEvent.class, event ->
                    ModTransferManager.get().send(MessageChannel.AMULET_UPGRADE_SCREEN_SWITCH, amulet.getType())
            );
            amuletsLayout.addChild(button);
        }

        rootElement = new Container()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, rootLayout, amuletsLayout);

        addChild(rootElement);
    }

    private Rectangle getRectangle(Stat stat, int index, boolean maxLevel) {
        val leftText = new Text(stat.getLocalizedName())
                .setAutoSkip(300)
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);

        val value = stat.getValue();

        String text;
        if (maxLevel) {
            text = stat.format(value, "§a", "§c");
        } else {
            val current = stat.format(value, "§7", "§7");
            val upgraded = stat.format(value * 1.1F, "§a", "§c");
            text = String.format("%s §r\uE430 %s", current, upgraded);
        }

        val rightText = new Text(text);
        rightText.setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT)
                .addFormatter(NumberTextFormatter.numberFormatter(rightText, new DecimalFormat("#,###.##")));

        return new Rectangle()
                .setColor(index % 2 == 0 ? Palette.GREY_MIDDLE_62 : Palette.GREY_DARK_62)
                .setSize(new V3(422, leftText.getSize().getY() + 16))
                .addChild(leftText, rightText);
    }

    private CarvedRectangle getLeftBlock(Amulet amulet) {
        val nameText = new Text(amulet.getLocalizedName())
                .setAutoSkip(300)
                .setOrigin(Relative.CENTER);
        val amuletRender = new ItemRender()
                .setItem(amulet.getItemStack())
                .setSize(new V3(150, 150));

        val upgradeItems = amulet.getUpgradeItems();
        val maxLevel = upgradeItems.isEmpty();

        val itemText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_UPGRADE_ITEMS_FOR_UPGRADE);
        val itemLayout = new HorizontalLayout()
                .setSpacing(14);
        var canBuy = true;
        for (val e : upgradeItems.entrySet()) {
            val itemName = e.getKey();
            val amount = e.getValue();
            val itemElement = new ItemElement(itemName, amount);
            itemLayout.addChild(itemElement);

            val enough = items.getOrDefault(itemName, 0L) >= amount;
            if (!enough) canBuy = false;
            val outlineColor = enough ? Palette.GREEN_LIGHT_62 : Palette.RED_LIGHT_62;
            itemElement.getImageLayout().setOutlineColor(outlineColor);
        }
        val itemContainer = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(itemText, itemLayout);
        itemContainer.setEnabled(!maxLevel);

        val leftLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText, amuletRender, itemContainer);

        val upgradeButton = new MaterialButton(ButtonColor.GREEN)
                .setSizeX(leftLayout.getSize().getX() - 28)
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM);
        if (maxLevel) {
            upgradeButton.setText(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_UPGRADE_MAX_LEVEL)
                    .setActiveInstant(false);
        } else {
            upgradeButton.setText(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_UPGRADE_UPGRADE, amulet.getLevel() + 1))
                    .setActiveInstant(canBuy);
        }

        upgradeButton.registerEvent(ButtonLeftActionEvent.class, event ->
                ModTransferManager.get().send(MessageChannel.AMULET_UPGRADE, amulet.getType())
        );

        return new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(leftLayout.getSize().add(0, upgradeButton.getSize().getY() + 14, 0))
                .addChild(leftLayout, upgradeButton);
    }

    private CarvedRectangle getRightBlock(Amulet amulet) {
        val maxLevel = amulet.getUpgradeItems().isEmpty();
        val statsLayout = new VerticalLayout()
                .setSpacing(14);
        val stats = amulet.getStats();
        for (var i = 0; i < stats.size(); i++) {
            val stat = stats.get(i);
            val element = getRectangle(stat, i, maxLevel);
            statsLayout.addChild(element);
        }

        val rightLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.TOP)
                .addChild(statsLayout);
        return new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(rightLayout.getSize())
                .addChild(rightLayout);
    }

    @Override
    public String getUniqueId() {
        return ID;
    }

    @Override
    public void onUpdate(Amulet amulet) {
        val leftBlock = getLeftBlock(amulet);
        val rightBlock = getRightBlock(amulet);

        val sizeY = Math.max(leftBlock.getSize().getY(), rightBlock.getSize().getY());
        leftBlock.setSizeY(sizeY);
        rightBlock.setSizeY(sizeY);

        rootLayout.clearChildren();
        rootLayout.addChild(leftBlock, rightBlock);
        rootElement.setSize(rootLayout.getSize());
    }

}
