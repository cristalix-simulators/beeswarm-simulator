package dev.matswuuu.beeswarm.mod.element.screen.hive;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.BeeData;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.BeeGlossaryPage;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.text.DecimalFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HiveInfoScreen extends AnimatedGuiScreen<CarvedRectangle> {

    public HiveInfoScreen(List<ClientBee> beeList, Map<ClientBee, BeeData> beeDataMap) {
        val beeDataList = beeDataMap.values();


        val titleText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_TITLE)
                .setPos(new V3(0, -28));
        val description = CollectionUtils.<String, Object>linkedMapOf(
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_BEES, beeDataMap.size(),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_GIFTED_BEES, getTotalGifted(beeList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_DOMINATING_COLOR, getDominatingColor(beeDataList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_GATHER,
                    getTotal(beeDataMap, BeeData::getGatherAmount, BeeUtil.GATHER, BeeUtil.GATHER_GIFTED),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_PRODUCTION,
                    getTotal(beeDataMap, BeeData::getProductionAmount, BeeUtil.PRODUCTION, BeeUtil.PRODUCTION_GIFTED),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_TOTAL_DAMAGE,
                    getTotal(beeDataMap, BeeData::getDamage, BeeUtil.DAMAGE, BeeUtil.DAMAGE_GIFTED),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_MIN_LEVEL, getMinLevel(beeList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_MAX_LEVEL, getMaxLevel(beeList),
                I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_DESCRIPTION_AVERAGE_LEVEL, getAverageLevel(beeList)
        );
        val descriptionLayout = new VerticalLayout()
                .setSpacing(8);
        for (val e : description.entrySet()) {
            val element = getDescriptionElement(e.getKey(), e.getValue());
            descriptionLayout.addChild(element);
        }

        val discoveredBeesScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(384, 0))
                .setOriginAndAlign(Relative.TOP_LEFT);
        discoveredBeesScroll.getLayout()
                .setColumns(5)
                .setSpacing(14);
        discoveredBeesScroll.getHandle()
                .setColor(Palette.GREY_62);
        discoveredBeesScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        val discoveredBees = new HashMap<BeeData, Integer>();
        for (val beeData : beeDataList) {
            discoveredBees.merge(beeData, 1, Integer::sum);
        }
        val discoveredGiftedBees = new HashMap<String, Integer>();
        for (val bee : beeList) {
            if (bee == null) continue;
            discoveredGiftedBees.merge(bee.getName(), bee.isGifted() ? 1 : 0, Integer::sum);
        }
        for (val e : discoveredBees.entrySet()) {
            val beeData = e.getKey();
            val amount = e.getValue();
            val giftedAmount = discoveredGiftedBees.get(beeData.getName());
            val element = getBeeElement(beeData, giftedAmount, amount);
            discoveredBeesScroll.addChild(element);
        }

        val children = discoveredBeesScroll.getChildCount();
        val rows = Math.min(3, Math.ceil(children / 5D));
        discoveredBeesScroll.setDisableBarOnInactive(children < 5)
                .setSizeY(rows * (64 + 8) + (rows - 1) * 14);

        val rootLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .addChild(descriptionLayout, discoveredBeesScroll);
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

    private Button getBeeElement(BeeData beeData, int giftedAmount, int amount) {
        val image = new Image(beeData.getIcon())
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        val amountText = new Text(String.valueOf(amount))
                .setPos(new V3(8, 8))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        val tooltipData = TooltipData.builder()
                .title(beeData.getLocalizedName())
                .linesArray(I18N.BEESWARM_ELEMENT_SCREEN_HIVE_INFO_OPEN_IN_GLOSSARY)
                .build();
        val button = new Button()
                .setButtonColor(ButtonColor.GREY_62)
                .setOutlineGradientHeight(giftedAmount * 2 / (double) amount)
                .setOutlineGradientColor(Palette.YELLOW_LIGHT_62)
                .setSize(new V3(64, 64))
                .addChild(image, amountText)
                .setTooltip(tooltipData);
        button.registerEvent(ButtonLeftActionEvent.class, event -> {
            BeeGlossaryPage.INSTANCE.open();
            BeeGlossaryPage.INSTANCE.select(beeData);
        });

        return button;
    }

    private long getTotalGifted(Collection<ClientBee> bees) {
        return bees.stream().filter(bee -> bee != null && bee.isGifted()).count();
    }

    private String getDominatingColor(Collection<BeeData> beeDataList) {
        return beeDataList.stream()
                .map(BeeData::getLocalizedColor)
                .collect(Collectors.toMap(color -> color, color -> 1, Integer::sum)).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("?");
    }

    private String getTotal(Map<ClientBee, BeeData> bees,
                            Function<BeeData, Integer> extraction,
                            double percent,
                            double giftedPercent) {
        var total = 0;
        for (val e : bees.entrySet()) {
            val bee = e.getKey();
            val value = extraction.apply(e.getValue());
            total += BeeUtil.getAmount(bee, value, percent, giftedPercent);
        }
        return String.format("num(%s)", total);
    }
    
    private int getMinLevel(Collection<ClientBee> beeSet) {
        return beeSet.stream()
                .filter(Objects::nonNull)
                .mapToInt(ClientBee::getLevel)
                .min()
                .orElse(1);
    }

    private int getMaxLevel(Collection<ClientBee> beeSet) {
        return beeSet.stream()
                .filter(Objects::nonNull)
                .mapToInt(ClientBee::getLevel)
                .max()
                .orElse(1);
    }

    private String getAverageLevel(Collection<ClientBee> beeSet) {
        val average = beeSet.stream()
                .filter(Objects::nonNull)
                .mapToInt(ClientBee::getLevel)
                .average()
                .orElse(1);
        return new DecimalFormat("###.##").format(average);
    }
    
}
