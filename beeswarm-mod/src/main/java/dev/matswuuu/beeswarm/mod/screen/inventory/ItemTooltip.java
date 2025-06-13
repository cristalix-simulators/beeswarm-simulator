package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.render.context.type.PostOverlay;
import gg.cristalix.enginex.render.tooltip.AbstractTooltip;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

public class ItemTooltip extends AbstractTooltip<CarvedRectangle> {

    public ItemTooltip(String localizedName, List<String> characteristics,
                       String description) {
        super(new CarvedRectangle());
        PostOverlay.add(element);

        val nameText = new Text(localizedName)
                .setUpperCase(true)
                .setBold(true)
                .setScale(1.24)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val nameCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(Palette.GREY_MIDDLE)
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText);

        val hasCharacteristics = !characteristics.isEmpty();
        val characteristicsLayout = new VerticalLayout(8)
                .setEnabled(hasCharacteristics);
        for (val characteristic : characteristics) {
            val text = new Text(characteristic);
            text.setScale(1.16)
                    .addFormatter(NumberTextFormatter.numberFormatter(text));
            characteristicsLayout.addChild(text);
        }

        val hasDescription = !description.isEmpty();
        val descriptionText = new Text(description)
                .setAutoSkip(290)
                .setColor(MinecraftColor.MINECRAFT_7);
        if (hasCharacteristics) descriptionText.setPos(new V3(0, 8));

        val layout = new VerticalLayout(8)
                .setPos(new V3(14, 58))
                .addChild(characteristicsLayout);
        if (hasDescription) layout.addChild(descriptionText);

        element.setShadowSize(36)
                .setColor(Palette.GREY_DARK)
                .setEnabled(false)
                .addChild(nameCarved, layout);

        var x = (nameText.getSize().getX() + 14) * 1.24;
        x = Math.max((layout.getSize().getX() + 14) * 1.16, x);
        x += 14;

        descriptionText.setAutoSkip(x - 28);
        nameCarved.setSize(new V3(x, 48));
        element.setSize(new V3(x, 48 + 10 + layout.getSize().getY() +
                (hasDescription ? 8 : 0) +
                (hasCharacteristics ? 14 : 0) ));
    }

    public ItemTooltip(String name, Collection<Stat> stats, String description) {
        this(name, stats.stream().map(Stat::getI18n).collect(Collectors.toList()), description);
    }

    public static ItemTooltip of(String itemName,
                                 List<String> characteristics,
                                 String description) {
        val localizedName = String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, itemName);
        return new ItemTooltip(localizedName, characteristics, description);
    }

    public static ItemTooltip of(String itemName,
                                 Collection<Stat> stats,
                                 String description) {
        val characteristics = stats.stream().map(Stat::getI18n).collect(Collectors.toList());
        return of(itemName, characteristics, description);
    }

    public static ItemTooltip of(String itemName) {
        val description = String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, itemName);
        return of(itemName, Collections.<String>emptyList(), description);
    }

}
