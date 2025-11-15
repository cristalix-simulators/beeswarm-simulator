package dev.matswuuu.beeswarm.amulet;

import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.beeswarm.util.StatFormatter;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatsMask extends Mask {

    VerticalLayout layout = new VerticalLayout();

    public StatsMask() {
        setOutlineColor(Palette.getOutlineColor(Palette.GRAY_DARK_62));
        addChild(layout);
    }

    private static Rectangle getRectangle(Stat stat, int index,
                                          float levelMultiplier) {
        val value = stat.getValue();
        val leftText = new Text(stat.getLocalizedName())
                .setAutoSkip(280)
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);

        String text;
        if (levelMultiplier == 0) {
            text = StatFormatter.formatValue(stat, value, "§a", "§c", "num(%s)");
        } else {
            val current = StatFormatter.formatValue(stat, value, "§7", "§7", "num(%s)");
            val upgraded = StatFormatter.formatValue(stat, value * levelMultiplier, "§a", "§c", "num(%s)");
            text = String.format("%s §r\uE430 %s", current, upgraded);
        }

        val rightText = NumberTextFormatter.newText(text, new DecimalFormat("#,###.##"));
        rightText.setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT);

        return new Rectangle()
                .setColor(index % 2 == 0 ? Palette.GREY_MIDDLE_62 : Palette.GREY_DARK_62)
                .setSize(new V3(422, leftText.getSize().getY() + 16))
                .addChild(leftText, rightText);
    }

    public static List<AbstractElement<?>> getStatElements(Collection<? extends Stat> stats,
                                                           float levelMultiplier) {
        var index = 0;
        val elements = new ArrayList<AbstractElement<?>>(stats.size());
        for (val stat : stats) {
            val e = getRectangle(stat, index++, levelMultiplier);
            elements.add(e);
        }
        return elements;
    }

    public static List<AbstractElement<?>> getStatElements(Map<String, Stat> stats,
                                                           float levelMultiplier) {
        return getStatElements(stats.values(), levelMultiplier);
    }

    public StatsMask setStats(Map<String, Stat> stats, float levelMultiplier) {
        layout.clearChildren().addChild(getStatElements(stats, levelMultiplier));
        setSize(layout.getSize());
        return this;
    }

    public StatsMask setStats(Map<String, Stat> stats) {
        return setStats(stats, 0);
    }

    public boolean hasStats() {
        return !layout.getChildren().isEmpty();
    }

}
