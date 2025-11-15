package dev.matswuuu.beeswarm.amulet.upgrade;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.StatsMask;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.item.element.ItemElement;
import dev.matswuuu.beeswarm.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.payload.amulet.upgrade.UpgradeAmuletPayload;
import dev.matswuuu.beeswarm.payload.amulet.upgrade.UpgradeSwitchPayload;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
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

import java.util.Collection;
import java.util.Map;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.button.MaterialButton;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpgradeAmuletMenu extends AnimatedGuiScreen<AbstractElement<?>> {

    Map<String, AbstractItem> items;
    AbstractLayout<?> rootLayout;

    public UpgradeAmuletMenu(Collection<Amulet> amulets) {
        val titleText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_UPGRADE_TITLE)
                .setPos(new V3(0, -28));
        rootLayout = new HorizontalLayout()
                .setSpacing(28);

        val amuletsLayout = new HorizontalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GREY_DARK_62)
                .setPos(new V3(0, 48))
                .setOrigin(Relative.TOP)
                .setAlign(Relative.BOTTOM)
                .setEnabled(amulets.size() > 1);
        for (var amulet : amulets) {
            val itemRender = new ItemRender()
                    .setItem(getItemStack(amulet))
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

            button.registerEvent(ButtonLeftActionEvent.class, event -> {
                val payload = new UpgradeSwitchPayload(amulet.getType());
                MessageService.get().sendJson(MessageChannel.AMULET_UPGRADE_SCREEN_SWITCH, payload);
            });
            amuletsLayout.addChild(button);
        }

        rootElement = new Container()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, rootLayout, amuletsLayout);

        addChild(rootElement);
    }

    private CarvedRectangle getLeftBlock(Amulet amulet,
                                         Map<String, Long> upgradeItems) {
        val nameText = new Text(amulet.getLocalizedName())
                .setAutoSkip(300)
                .setOrigin(Relative.CENTER);
        val amuletRender = new ItemRender()
                .setItem(getItemStack(amulet))
                .setSize(new V3(150, 150));

        val maxLevel = upgradeItems.isEmpty();

        val itemText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_UPGRADE_ITEMS_FOR_UPGRADE);
        val itemLayout = new HorizontalLayout()
                .setSpacing(14);
        var canBuy = true;
        for (val e : upgradeItems.entrySet()) {
            val itemName = e.getKey();
            val item = e.getValue();
            val itemElement = new ItemElement(itemName, item);
            itemLayout.addChild(itemElement);

            val enough = items.containsKey(itemName) && items.get(itemName).getAmount() >= item;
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

        upgradeButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val payload = new UpgradeAmuletPayload(amulet.getType());
            MessageService.get().sendJson(MessageChannel.AMULET_UPGRADE, payload);
        });

        return new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(leftLayout.getSize().add(0, upgradeButton.getSize().getY() + 14, 0))
                .addChild(leftLayout, upgradeButton);
    }

    private CarvedRectangle getRightBlock(Amulet amulet,
                                          Map<String, Long> upgradeItems) {
        val statsLayout = new StatsMask()
                .setStats(amulet.getStats(), upgradeItems.isEmpty() ? 0 : Amulet.STAT_MULTIPLIER);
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

    private ItemStack getItemStack(Amulet amulet) {
        return ItemBuilder.builder(Items.CLAY_BALL)
                .tagInfo("beeswarm", amulet.getName())
                .get();
    }

    public void update(OpenUpgradeAmuletMenuPayload payload) {
        this.items = payload.getPlayerItems();
        val amulet = payload.getAmulets().get(payload.getAmuletIndex());
        val upgradeItems = payload.getUpgradeItems();
        val leftBlock = getLeftBlock(amulet, upgradeItems);
        val rightBlock = getRightBlock(amulet, upgradeItems);

        val sizeY = Math.max(leftBlock.getSize().getY(), rightBlock.getSize().getY());
        leftBlock.setSizeY(sizeY);
        rightBlock.setSizeY(sizeY);

        rootLayout.clearChildren();
        rootLayout.addChild(leftBlock, rightBlock);
        rootElement.setSize(rootLayout.getSize());
    }

}
