package dev.matswuuu.beeswarm.screen.shop;

import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

public class Screen extends GuiScreen {

    int limit = 5;
    double maxScale = 1.24;
    List<CarvedRectangle> elements = new ArrayList<>();
    HorizontalLayout layout;

    int index;

    public Screen() {
        layout = new HorizontalLayout(108)
                .setOriginAndAlign(Relative.CENTER);

        for (int i = 0; i < 25; i++) {
            val text = new Text(String.valueOf(i)).setScale(1.34);
            val a = new CarvedRectangle()
                    .setColor(Palette.BLACK)
                    .setSize(new V3(150, 150))
                    .setOriginAndAlign(Relative.CENTER)
                    .addChild(text);
            elements.add(a);
        }

        addChild(layout);
        move(1);
    }

    @Override
    public void keyTyped(dev.xdark.clientapi.gui.Screen screen, char c, int code) {
        if (code == Keyboard.KEY_LEFT) move(1);
        else if (code == Keyboard.KEY_RIGHT) move(-1);
        else super.keyTyped(screen, c, code);
    }

    private void move(int side) {
        val lastIndex = elements.size() - 1;
        if (side < 0) index = Math.min(index + 1, lastIndex);
        else index = Math.max(index - 1, 0);

        elements.forEach(e -> e.setAlpha(1));

        val spacing = layout.getSpacing();
        val selected = elements.get(index)
                .setOffsetX(spacing * (maxScale - 1) * 2)
                .setScale(maxScale);

        val map = new TreeMap<Integer, AbstractElement<?>>(){{
            put(limit / 2, selected);
        }};

        val half = limit / 2;
        for (int i = 1, j = half; i < half + 1; i++, j--) {
            val scale = maxScale * j * 0.02 + 1;

            // left
            if (index - i >= 0) {
                val e = elements.get(index - i)
                        .setOffsetX(spacing * (scale - 1))
                        .setScale(scale);
                map.put(j - 1, e);
            } else {
                map.put(Integer.MIN_VALUE + i, elements.get(lastIndex - i).setAlpha(0));
            }

            // right
            if (index + i <= elements.size() - 1) {
                val e = elements.get(index + i)
                        .setOffsetX(-spacing * (scale - 1))
                        .setScale(scale);
                map.put(limit - j, e);
            } else {
                map.put(Integer.MAX_VALUE - i, elements.get(i).setAlpha(0));
            }
        }

        layout.clearChilds();
        map.values().forEach(e -> layout.addChild(e));
    }

}
