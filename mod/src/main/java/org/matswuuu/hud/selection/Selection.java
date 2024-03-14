package org.matswuuu.hud.selection;

import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.List;

public class Selection extends GuiScreen {
    public Selection(List<String> names, List<String> labels, List<String> descriptions) {
        val flex = new Flex(LayoutPriority.HORIZONTAL, 1000, 30);

        val size = labels.size();
        for (int i = 0; i < size; i++)
            flex.addChild(
                    createContainer(names.get(i), labels.get(i), descriptions.get(i)));

        val scrollView = new VerticalScrollView<Flex>()
                .setSize(new V3(1000, 600))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(flex);

        addChild(scrollView);
    }

    private AbstractElement createContainer(String name, String labelText, String descriptionText) {
        val label = new Text(labelText)
                .setPos(new V3(-20, 20))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .setScale(new V3(1.2, 1.2));

        val description = new Text(descriptionText)
                .setPos(new V3(-20, 0))
                .setOriginAndAlign(Relative.RIGHT);

        val button = new Button(ButtonColor.GREY)
                .setSize(new V3(300, 200))
                .setColor(Palette.BLACK.alpha(0.3))
                .addChild(label, description);

        button.onLeftClick(e ->
                new ModTransfer()
                        .writeString(name)
                        .send("bss:tp_world"));

        return button;
    }
}
