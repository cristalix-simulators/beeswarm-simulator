package dev.matswuuu.beeswarm.mod.screen.slot;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.glossary.GlossaryScreen;
import dev.matswuuu.beeswarm.mod.glossary.page.bee.BeeData;
import dev.matswuuu.beeswarm.mod.glossary.page.bee.element.BeeGlossaryPage;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.annotations.JsonParticleData;
import gg.cristalix.particle.system.values.RandomPatternColorValue;
import gg.cristalix.particle.system.zone.SphereParticleZone;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.scrollview.AbstractScrollView;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.scrollview.type.HorizontalScrollView;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Container;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlotScreen extends AnimatedGuiScreen<HorizontalLayout> {

    ConfirmationModal confirmationModal = new ConfirmationModal();
    BeeFeedModal beeFeedModal = new BeeFeedModal();
    JellyModal jellyModal = new JellyModal();

    @JsonParticleData("/particles/screen/hive-slot.json")
    @NonFinal
    ParticleData particleData;
    @NonFinal
    double animationStep;

    public HiveSlotScreen() {
        rootElement = new HorizontalLayout()
                .setSpacing(28)
                .setOriginAndAlign(Relative.CENTER);
        addChild(rootElement);
        addModal(confirmationModal);
        addModal(beeFeedModal);
        addModal(jellyModal);
    }

    private static Color getDarkerColor(Color color, double factor) {
        return new Color(color.getR() * factor, color.getG() * factor, color.getB() * factor);
    }

    private Rectangle getDescription(String text, Object value, int index) {
        val leftText = new Text(text)
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val rightText = new Text(String.valueOf(value));
        rightText.setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT)
                .addFormatter(NumberTextFormatter.numberFormatter(rightText));
        return new Rectangle()
                .setColor(index % 2 == 0 ? Palette.GREY_MIDDLE_62 : Palette.GREY_DARK_62)
                .setSize(new V3(406, 32))
                .addChild(leftText, rightText);
    }

    private String formatUpdateValue(double current, double next) {
        return String.format("§7num(%s) §r\uE430 §anum(%s)", current, next);
    }

    private String getUpgradeValue(ClientBee bee, int value,
                                   double percent, double giftedPercent) {
        val level = bee.getLevel();
        val gifted = bee.isGifted();
        val current = BeeUtil.getAmount(level, gifted, value, percent, giftedPercent);
        val next = BeeUtil.getAmount(level + 1, gifted, value, percent, giftedPercent);
        return formatUpdateValue(current, next);
    }

    private Container getLeftBlock(ClientBee bee, BeeData beeData) {
        var texture = ItemBuilder.builder(Item.of(337))
                .tagInfo("beeswarm", "basic-hive-slot")
                .get();
        var beeRarity = BeeRarity.NONE;
        if (bee != null) {
            texture = bee.getTexture();
            beeRarity = beeData.getRarity();
        }

        val beeItemRender = new ItemRender(texture)
                .setSize(new V3(250, 250))
                .setOriginAndAlign(Relative.CENTER);
        particleData = particleData.toBuilder()
                .color(new RandomPatternColorValue(beeRarity.getColors()))
                .build();
        val particleSystem = new ParticleSystem()
                .setOriginAndAlign(Relative.CENTER)
                .addChild(beeItemRender);
        particleSystem.spawnParticleRepeat(
                particleData,
                SphereParticleZone.createXY(5),
                new V3(),
                beeRarity.getParticles(),
                20
        );

        val beeContainer = new Container()
                .setSizeX(350)
                .setOriginAndAlign(Relative.LEFT)
                .addChild(particleSystem);
        beeItemRender.registerEvent(PreRenderEvent.class, event -> {
            if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
            else animationStep += 0.05;
            beeContainer.setPosY(Math.sin(animationStep / 3) * 0.2 * 116);
        });

        return beeContainer;
    }

    private CarvedRectangle getItemScroll(int beeIndex,
                                          List<InventoryItem> items) {
        val emptyText = new Text(I18N.BEESWARM_INVENTORY_EMPTY)
                .setScale(1.48)
                .setOriginAndAlign(Relative.CENTER);
        emptyText.setEnabled(false);

        val oldScroll = getElementById("item-scroll", AbstractScrollView.class);
        val itemScroll = new HorizontalScrollView<>(HorizontalLayout.class)
                .setId("item-scroll")
                .setScrollProgress(oldScroll == null ? 0 : oldScroll.getScrollProgress())
                .setSize(new V3(406, 64))
                .setPos(new V3(14, 14))
                .setColor(Palette.GREY_DARK_62);
        itemScroll.getLayout()
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        for (val item : items) {
            val element = new HiveSlotItemElement(item);
            element.registerEvent(ButtonLeftActionEvent.class, event -> {
            val itemName = item.getName();
            val amount = item.getAmount();

            switch (item.getCategory()) {
                case EGG:
                    confirmationModal.open("beeswarm.inventory.use2", () -> {
                        ModTransferManager.get().send(
                                MessageChannel.HIVE_SLOT_ITEM_USE, beeIndex, itemName, 1L);
                    });
                    break;
                case OTHER:
                    jellyModal.open(beeIndex, itemName, amount, itemName.contains("star"));
                    break;
                case TREAT:
                    DynamicElementService.get().addLoadingElement(beeFeedModal);
                    ModTransferManager.get().send(MessageChannel.HIVE_SLOT_FEED_BEE_MODAL_REQUEST, beeIndex, itemName);
                    break;
            }
        });

            itemScroll.addChild(element);
        }

        return new CarvedRectangle()
                .setSize(new V3(406 + 28, 14 + 64 + 10 + 4 + 14))
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(emptyText, itemScroll);
    }

    private VerticalLayout getRightBlock(int beeIndex,
                                         ClientBee bee,
                                         BeeData beeData,
                                         List<InventoryItem> items) {
        var level = 0;
        var bond = 0L;
        var nextBond = 0L;
        var localizedName = "???";
        var rarity = BeeRarity.NONE;
        if (bee != null) {
            level = bee.getLevel();
            bond = bee.getBond();
            nextBond = BeeUtil.getNextBond(bond);
            localizedName = beeData.getLocalizedName();
            rarity = beeData.getRarity();
        }

        val defaultColor = rarity.getColors()[0];
        val beeNameText = new Text(localizedName)
                .setUpperCase(true)
                .setBold(true)
                .setScale(1.32)
                .setColor(defaultColor)
                .setTooltip(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_SLOT_OPEN_IN_GLOSSARY);
        if (bee != null) {
            beeNameText.registerEvent(HoverEvent.class, event -> {
                val isHover = event.isHover();
                beeNameText.setUnderlined(isHover);
                if (isHover) {
                    SimpleAnimation.playColor(
                            beeNameText,
                            getDarkerColor(defaultColor, 0.7),
                            Animation.DEFAULT_ANIMATION_SPEED,
                            EasingFunc.EASE_OUT_CUBIC
                    );
                } else {
                    Animation.stop(beeNameText, "simple_color");
                    beeNameText.setColor(defaultColor);
                }
            });
            beeNameText.registerEvent(MouseLeftReleaseEvent.class, event -> {
                SimpleAnimation.playColor(
                        beeNameText,
                        getDarkerColor(defaultColor, 0.5),
                        Animation.DEFAULT_ANIMATION_SPEED,
                        EasingFunc.EASE_OUT_CUBIC
                );
                GlossaryScreen.open(BeeGlossaryPage.NAME, beeData.getName());
            });
        }

        val levelText = new Text(I18n.of(I18N.BEESWARM_BEE_LEVEL, level))
                .setOriginAndAlign(Relative.LEFT);
        val bondText = new Text(String.format("%s/%s", NumberFormatter.formatNumber(bond), NumberFormatter.formatNumber(nextBond)))
                .setAutoSkip(10)
                .setOriginAndAlign(Relative.RIGHT);
        val textContainer = new Container()
                .setSize(new V3(406, levelText.getSize().getY()))
                .addChild(levelText, bondText);
        val progressBar = new ProgressBar((double) bond / nextBond)
                .setCarveSize(2)
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(406, 10))
                .setOriginAndAlign(Relative.TOP_LEFT);
        progressBar.getBar()
                .setSizeY(8)
                .setColor(Palette.GREEN);
        val levelLayout = new VerticalLayout()
                .setSpacing(8)
                .addChild(textContainer, progressBar);
        val decimalFormat = new DecimalFormat("#,###");
        levelLayout.setTooltip(String.format("%s/%s",
                decimalFormat.format(bond), decimalFormat.format(nextBond)));

        Map<String, Object> characteristics;
        if (bee == null) {
            characteristics = CollectionUtils.linkedMapOf(
                    I18N.BEESWARM_BEE_HIVE_COLOR, "?",
                    I18N.BEESWARM_BEE_HIVE_RARITY, "?",
                    I18N.BEESWARM_BEE_HIVE_GATHER_AMOUNT, "?",
                    I18N.BEESWARM_BEE_HIVE_PRODUCTION_AMOUNT, "?",
                    I18N.BEESWARM_BEE_HIVE_DAMAGE, "?",
                    I18N.BEESWARM_BEE_HIVE_SPEED, "?",
                    I18N.BEESWARM_BEE_HIVE_GIFTEDNESS, "?"
            );
        } else {
            characteristics = CollectionUtils.linkedMapOf(
                    I18N.BEESWARM_BEE_HIVE_COLOR, beeData.getLocalizedColor(),
                    I18N.BEESWARM_BEE_HIVE_RARITY, beeData.getRarity().getLocalizedName(),
                    I18N.BEESWARM_BEE_HIVE_GATHER_AMOUNT, getUpgradeValue(bee, beeData.getGatherAmount(), BeeUtil.GATHER, BeeUtil.GATHER_GIFTED),
                    I18N.BEESWARM_BEE_HIVE_PRODUCTION_AMOUNT, getUpgradeValue(bee, beeData.getProductionAmount(), BeeUtil.PRODUCTION, BeeUtil.PRODUCTION_GIFTED),
                    I18N.BEESWARM_BEE_HIVE_DAMAGE, getUpgradeValue(bee, beeData.getDamage(), BeeUtil.DAMAGE, BeeUtil.DAMAGE_GIFTED),
                    I18N.BEESWARM_BEE_HIVE_SPEED, formatUpdateValue(bee.getSpeed() * 100, BeeUtil.getSpeed(level + 1, bee.isGifted()) * 100),
                    I18N.BEESWARM_BEE_HIVE_GIFTEDNESS, bee.isGifted() ?
                            I18N.BEESWARM_UTIL_YES_FIRST_CAPITAL_LETTER : I18N.BEESWARM_UTIL_NO_FIRST_CAPITAL_LETTER
            );
        }
        val descriptionLayout = new VerticalLayout()
                .setOutlineColor(Palette.GREY_28)
                .addChild();
        var index = 0;
        for (val e : characteristics.entrySet()) {
            val element = getDescription(e.getKey(), e.getValue(), index++);
            descriptionLayout.addChild(element);
        }
        val descriptionMask = new Mask()
                .setSize(descriptionLayout.getSize())
                .addChild(descriptionLayout);

        val topLayout =  new VerticalLayout()
                .setInset(14)
                .setSpacing(18)
                .setColor(Palette.GREY_DARK_62)
                .addChild(beeNameText, levelLayout, descriptionMask);

        return new VerticalLayout()
                .setSpacing(14)
                .addChild(topLayout, getItemScroll(beeIndex, items));
    }

    public void update(int beeIndex, ClientBee bee,
                       BeeData beeData, List<InventoryItem> items) {
        val rightBlock = getRightBlock(beeIndex, bee, beeData, items);
        val leftBlock = getLeftBlock(bee, beeData)
                .setSizeY(rightBlock.getSize().getY());

        rootElement.clearChildren();
        rootElement.addChild(leftBlock, rightBlock);
    }

}
