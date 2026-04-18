package dev.matswuuu.beeswarm.item.inventory.control;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.CountableStat;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.ProgressiveStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.payload.item.inventory.ResponseStatsPayload;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.beeswarm.util.StatFormatter;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.text.DecimalFormat;
import java.util.ArrayList;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatScrollView extends Container {

    VerticalScrollView<GridLayout> scrollView;
    Text loadingText;

    public StatScrollView() {
        this.scrollView = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(606, 382));
        scrollView.getLayout()
                .setRows(-1)
                .setColumns(1);
        scrollView.getHandle()
                .setColor(Palette.GREY_62);
        scrollView.getBar()
                .setColor(Palette.GREY_DARK_62);

        loadingText = new Text("\uF03A")
                .setScale(1.36)
                .setOriginAndAlign(Relative.CENTER);

        setSize(new V3(606, 382));
        setPos(new V3(14, 14));
        setEnabled(false);
        addChild(scrollView, loadingText);
    }

    private static String getCalculationType(Stat stat) {
        var statClass = stat.getClass();
        if (statClass == CountableStat.class) {
            return I18N.BEESWARM_STAT_CALCULATION_COUNTABLE;
        } else if (statClass == PercentageStat.class) {
            return I18N.BEESWARM_STAT_CALCULATION_PERCENTAGE;
        } else if (statClass == ProgressiveStat.class) {
            return I18N.BEESWARM_STAT_CALCULATION_PROGRESSIVE;
        }

        throw new IllegalArgumentException(String.format("Unknown stat class: %s", statClass));
    }

    private Rectangle getRectangle(Stat stat,
                                   float minValue,
                                   float maxValue,
                                   int index) {
        val value = Math.max(minValue, Math.min(maxValue, stat.multipliedValue()));
        val copy = stat.copy();
        copy.setValue(value);

        val description = new ArrayList<String>();
        if (maxValue < Float.MAX_VALUE) {
            description.add(I18n.of(I18N.BEESWARM_STAT_MAX_VALUE,
                    StatFormatter.formatValue(stat, maxValue, "§a", "§c", "num((%s))")));
        }
        description.add(I18n.of(I18N.BEESWARM_STAT_CALCULATION_TYPE, getCalculationType(stat)));

        val tooltipData = TooltipData.builder()
                .autoSkip(300)
                .lines(description)
                .build();

        val leftText = new Text(stat.getLocalizedName())
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val rightText = NumberTextFormatter.newText(copy.formatValue("§a", "§c", "num(%s)"), new DecimalFormat("#,###.##"))
                .setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT);
        return new Rectangle()
                .setColor(index % 2 == 0 ? Palette.GREY_MIDDLE_62 : Palette.GREY_DARK_62)
                .setSize(new V3(606, 32))
                .addChild(leftText, rightText)
                .setTooltip(tooltipData);
    }

    public void update(ResponseStatsPayload payload) {
        val minValues = payload.getMinValues();
        val maxValues = payload.getMaxValues();
        val statMap = payload.getStatMap();

        scrollView.clearChildren();
        loadingText.setEnabled(false);

        var i = 0;
        for (val stat : statMap.values()) {
            val name = stat.getName();
            val minValue = minValues.getOrDefault(name, 0F);
            val maxValue = maxValues.getOrDefault(name, Float.MAX_VALUE);
            val rectangle = getRectangle(stat, minValue, maxValue, i++);
            scrollView.addChild(rectangle);
        }
    }

    public void pendUpdate() {
        scrollView.clearChildren();
        loadingText.setEnabled(true);
        MessageService.get().sendJson(MessageChannel.STATS_REQUEST, null);
    }

}
