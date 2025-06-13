package dev.matswuuu.beeswarm.mod.hive.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.ClientBee;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.glossary.GlossaryScreen;
import dev.matswuuu.beeswarm.mod.glossary.page.bee.BeeData;
import dev.matswuuu.beeswarm.mod.glossary.page.bee.element.BeeGlossaryPage;
import dev.matswuuu.beeswarm.mod.utils.VipUtil;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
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
public class HiveInfoScreen extends AnimatedGuiScreen<CarvedRectangle> {

    Map<String, BeeData> beeDataMap;

    public HiveInfoScreen(Map<String, BeeData> beeDataMap,
                          List<ClientBee> beeList,
                          Set<String> discoveredBees) {
        this.beeDataMap = beeDataMap;

        val titleText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_TITLE)
                .setPos(new V3(0, -28));
        val description = CollectionUtils.<String, Object>linkedMapOf(
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_BEES, beeList.size(),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_GIFTED_BEES, BeeUtil.getTotalGifted(beeList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_DOMINATING_COLOR, getDominatingColor(beeList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_GATHER,
                    getTotal(beeList, BeeData::getGatherAmount, BeeUtil.GATHER, BeeUtil.GATHER_GIFTED),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_PRODUCTION,
                    getTotal(beeList, BeeData::getProductionAmount, BeeUtil.PRODUCTION, BeeUtil.PRODUCTION_GIFTED),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_DAMAGE,
                    getTotal(beeList, BeeData::getDamage, BeeUtil.DAMAGE, BeeUtil.DAMAGE_GIFTED),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_DISCOVERED_BEES, discoveredBees.size(),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_MIN_LEVEL, BeeUtil.getMinLevel(beeList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_MAX_LEVEL, BeeUtil.getMaxLevel(beeList),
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

        val currentBees = new HashMap<BeeData, Integer>();
        for (val bee : beeList) {
            val beeData = beeDataMap.get(bee.getName());
            currentBees.merge(beeData, 1, Integer::sum);
        }
        val currentGiftedBees = new HashMap<String, Integer>();
        for (val bee : beeList) {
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
        if (VipUtil.isVip()) {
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

        val rootLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .addChild(descriptionLayout, beesScroll);
        rootElement = new CarvedRectangle()
                .setSize(rootLayout.getSize())
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, rootLayout);
        addChild(rootElement);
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

    private VerticalLayout getBeeElement(BeeData beeData, int giftedAmount,
                                         int amount, ButtonColor buttonColor) {
        val image = new Image(beeData.getIcon())
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        val amountText = new Text(amount == 0 ? "" : String.valueOf(amount))
                .setPos(new V3(8, 0))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        val tooltipData = TooltipData.builder()
                .title(beeData.getLocalizedName())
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
                GlossaryScreen.open(BeeGlossaryPage.NAME, beeData.getName())
        );

        return new VerticalLayout()
                .setSpacing(-8)
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(button, amountText);
    }

    private String getDominatingColor(List<ClientBee> beeList) {
        return beeList.stream()
                .map(bee -> beeDataMap.get(bee.getName()))
                .map(BeeData::getLocalizedColor)
                .collect(Collectors.toMap(color -> color, color -> 1, Integer::sum)).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("?");
    }

    private String getTotal(List<ClientBee> bees,
                            Function<BeeData, Integer> extraction,
                            double percent,
                            double giftedPercent) {
        var total = 0;
        for (val bee : bees) {
            if (bee == null) continue;
            var beeData = beeDataMap.get(bee.getName());
            val value = extraction.apply(beeData);
            total += BeeUtil.getAmount(bee, value, percent, giftedPercent);
        }
        return String.format("num(%s)", total);
    }

}
