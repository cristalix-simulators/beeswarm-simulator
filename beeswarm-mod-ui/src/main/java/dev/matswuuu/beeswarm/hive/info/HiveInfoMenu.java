package dev.matswuuu.beeswarm.hive.info;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.bee.BeeData;
import dev.matswuuu.beeswarm.data.bee.BeeTypeData;
import dev.matswuuu.beeswarm.glossary.GlossaryService;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.color.util.ColorUtil;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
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

import java.text.DecimalFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveInfoMenu extends GuiScreenResize<CarvedRectangle> {

    Map<String, BeeTypeData> beeDataMap;

    public HiveInfoMenu(Map<String, BeeTypeData> beeDataMap,
                        List<BeeData> beeList,
                        Set<String> discoveredBees) {
        super(new CarvedRectangle());
        this.beeDataMap = beeDataMap;

        val titleText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_TITLE)
                .setPos(new V3(0, -28));
        val description = CollectionUtils.<String, Object>linkedMapOf(
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_BEES,
                beeList.stream().filter(Objects::nonNull).count(),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_GIFTED_BEES,
                    BeeUtil.getTotalGifted(beeList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_DOMINATING_COLOR,
                    BeeUtil.getDominatingColor(beeList, beeDataMap),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_GATHER,
                    getTotal(beeList, BeeTypeData::getGatherAmount, BeeUtil.GATHER, BeeUtil.GATHER_GIFTED),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_PRODUCTION,
                    getTotal(beeList, BeeTypeData::getProductionAmount, BeeUtil.PRODUCTION, BeeUtil.PRODUCTION_GIFTED),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_DAMAGE,
                    getTotal(beeList, BeeTypeData::getDamage, BeeUtil.DAMAGE, BeeUtil.DAMAGE_GIFTED),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_DISCOVERED_BEES,
                    discoveredBees == null ? "\uE36A" : discoveredBees.size(),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_MIN_LEVEL,
                    BeeUtil.getMinLevel(beeList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_MAX_LEVEL,
                    BeeUtil.getMaxLevel(beeList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_AVERAGE_LEVEL,
                    new DecimalFormat("###.##").format(BeeUtil.getAverageLevel(beeList))
        );
        val descriptionLayout = new VerticalLayout()
                .setSpacing(8);
        for (val e : description.entrySet()) {
            val element = getDescriptionElement(e.getKey(), e.getValue());
            descriptionLayout.addChild(element);
        }

        val beesScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(384, 0))
                .setOriginAndAlign(Relative.TOP_LEFT);
        beesScroll.getLayout()
                .setColumns(5)
                .setSpacing(14);
        beesScroll.getHandle()
                .setColor(Palette.GREY_62);
        beesScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        val currentBees = new HashMap<BeeTypeData, Integer>();
        for (val bee : beeList) {
            if (bee == null) continue;
            val beeData = beeDataMap.get(bee.getName());
            currentBees.merge(beeData, 1, Integer::sum);
        }
        val currentGiftedBees = new HashMap<String, Integer>();
        for (val bee : beeList) {
            if (bee == null) continue;
            currentGiftedBees.merge(bee.getName(), bee.isGifted() ? 1 : 0, Integer::sum);
        }
        for (val e : currentBees.entrySet()) {
            val beeData = e.getKey();
            val amount = e.getValue();
            val giftedAmount = currentGiftedBees.get(beeData.getName());
            if (giftedAmount == null) continue;

            val element = getBeeElement(beeData, giftedAmount, amount, ButtonColor.GREY_62);
            beesScroll.addChild(element);
        }

        if (discoveredBees != null) { // If player is vip
            for (val discoveredBee : discoveredBees) {
                if (currentGiftedBees.containsKey(discoveredBee)) continue;

                val beeData = beeDataMap.get(discoveredBee);
                val element = getBeeElement(beeData, 0, 0, ButtonColor.RED_62);
                beesScroll.addChild(element);
            }
        }

        val children = beesScroll.getChildCount();
        val rows = Math.min(3, Math.ceil(children / 5D));
        beesScroll.setDisableBarOnInactive(children < 5)
                .setSizeY(rows * (64 + 8) + (rows - 1) * 14);

        val shareText = setupShare();
        val rootLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .addChild(descriptionLayout, shareText, beesScroll);
        getRootElement()
                .setSize(rootLayout.getSize())
                .setColor(Palette.GREY_DARK_62)
                .addChild(titleText, rootLayout);
        setOpenAnimation(true);
        setCloseAnimation(true);
    }

    private Container getDescriptionElement(String text, Object value) {
        val leftText = new Text(text)
                .setOriginAndAlign(Relative.LEFT);
        val rightText = new Text(String.valueOf(value));
        rightText.setOriginAndAlign(Relative.RIGHT)
                .addFormatter(NumberTextFormatter.numberFormatter(rightText));
        return new Container()
                .setSize(new V3(398, 16))
                .addChild(leftText, rightText);
    }

    private VerticalLayout getBeeElement(BeeTypeData beeTypeData, int giftedAmount,
                                         int amount, ButtonColor buttonColor) {
        val icon = String.format(I18NPattern.BEE_ICON_TEXTURE_PATTERN, beeTypeData.getName());
        val image = new Image()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        ImageUtil.setTexture(image, icon);
        val amountText = new Text(amount == 0 ? "" : String.valueOf(amount))
                .setPos(new V3(8, 0))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        var localizedName = String.format(I18NPattern.BEE_LOCALIZED_NAME_PATTERN, beeTypeData.getName());
        localizedName = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(localizedName);
        localizedName = "§l" + localizedName.replaceAll("§.", "").toUpperCase();
        val tooltipData = TooltipData.builder()
                .title(localizedName)
                .linesArray(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_OPEN_IN_GLOSSARY)
                .build();
        val button = new Button()
                .setButtonColor(buttonColor)
                .setOutlineGradientHeight(giftedAmount * 2 / (double) amount)
                .setOutlineGradientColor(Palette.YELLOW_LIGHT_62)
                .setSize(new V3(64, 64))
                .addChild(image)
                .setTooltip(tooltipData);
        button.registerEvent(ButtonLeftActionEvent.class, event ->
                BeanInjector.getInstance().get(GlossaryService.class).open("bee", beeTypeData.getName())
        );

        return new VerticalLayout()
                .setSpacing(-8)
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(button, amountText);
    }

    private String getTotal(List<BeeData> bees,
                            Function<BeeTypeData, Integer> extraction,
                            double percent,
                            double giftedPercent) {
        val total = BeeUtil.getTotal(bees, beeDataMap, extraction, percent, giftedPercent);
        return String.format("num(%s)", total);
    }

    private Text setupShare() {
        val color = MinecraftColor.MINECRAFT_7;
        val text = new Text(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_SHARE)
                .setColor(color);

        text.registerEvent(HoverEvent.class, event -> {
            val isHover = event.isHover();
            text.setUnderlined(isHover);

            if (isHover) {
                SimpleAnimation.playColor(text, ColorUtil.darken(color, 30),
                        Animation.DEFAULT_ANIMATION_SPEED, EasingFunc.EASE_OUT_CUBIC);
            } else {
                Animation.stop(text, "simple_color");
                text.setColor(color);
            }
        });
        text.registerEvent(MouseLeftReleaseEvent.class, event -> {
            SimpleAnimation.playColor(text, ColorUtil.darken(color, 50),
                    Animation.DEFAULT_ANIMATION_SPEED, EasingFunc.EASE_OUT_CUBIC);
            ModTransferManager.get().send(MessageChannel.HIVE_INFO_MENU_SHARE);
            close();
        });

        return text;
    }

}
