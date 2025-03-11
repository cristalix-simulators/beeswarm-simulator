package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.data.stat.StatDefinition;
import dev.matswuuu.beeswarm.mod.element.shop.ItemElement;
import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.text.DecimalFormat;

public class Test extends GuiScreen {

    public Test(Amulet amulet) {
        val nameText = new Text(amulet.getLocalizedName());
        val amuletRender = new ItemRender()
                .setItem(amulet.getItemStack())
                .setSize(new V3(150, 150));


        val itemText = new Text("Предметы для улучшения");
        val itemLayout = new HorizontalLayout()
                .setSpacing(14);
        for (int i = 0; i < 3; i++) {
            val item = new ItemElement("blueberry", 10);
            itemLayout.addChild(item);
        }
        val itemContainer = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(itemText, itemLayout);

        val leftLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText, amuletRender, itemContainer);

        val upgradeButton = new MaterialButton("Улучшить", ButtonColor.GREEN)
                .setSizeX(leftLayout.getSize().getX() - 28)
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM);

        val leftBlock = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(leftLayout.getSize().add(0, upgradeButton.getSize().getY() + 14, 0))
                .addChild(leftLayout, upgradeButton);




        val statsLayout = new VerticalLayout()
                .setSpacing(14);
        val stats = amulet.getStats();
        for (var i = 0; i < stats.size(); i++) {
            val stat = stats.get(i);
            val element = getRectangle(stat, i);
            statsLayout.addChild(element);
        }

        val rightLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.TOP)
                .addChild(statsLayout);
        val rightBlock = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .setSize(rightLayout.getSize())
                .addChild(rightLayout);

        val sizeY = Math.max(leftBlock.getSize().getY(), rightBlock.getSize().getY());
        leftBlock.setSizeY(sizeY);
        rightBlock.setSizeY(sizeY);

        val titleText = new Text("Улучшение амулета")
                .setPos(new V3(0, -28));
        val rootLayout = new HorizontalLayout()
                .setSpacing(28)
                .addChild(leftBlock, rightBlock);
        val rootElement = new Container()
                .setSize(rootLayout.getSize())
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, rootLayout);

        addChild(rootElement);
    }

    private Rectangle getRectangle(Stat stat, int index) {
        val leftText = new Text(stat.getLocalizedName())
                .setAutoSkip(300)
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);

        val value = stat.getValue();
        val defaultValue = stat.getDefaultValue();
        val current = stat.format(value - defaultValue, "§7", "§7");
        val upgraded = stat.format(value * 1.1F - defaultValue, "§a", "§c");
        val rightText = new NumericText(String.format("%s §r\uE430 %s", current, upgraded))
                .setDecimalFormat(new DecimalFormat("#,###.##"))
                .setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT);

        return new Rectangle()
                .setColor(index % 2 == 0 ? Palette.GREY_MIDDLE_62 : Palette.GREY_DARK_62)
                .setSize(new V3(422, leftText.getSize().getY() + 16))
                .addChild(leftText, rightText);
    }
}
