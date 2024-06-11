package org.matswuuu.quest;

import lombok.val;
import ru.cristalix.enginex.element.AbstractLayout;
import ru.cristalix.enginex.util.V3;

public class LayoutContainer extends AbstractLayout<LayoutContainer> {

    public LayoutContainer() {
        getColor().setA(0);
    }

    @Override
    public void rescale() {
        for (val quest : getChilds()) {
            val index = childs.indexOf(quest);
            val size = quest.getSize();

            double previous = 0;
            if (index - 2 > -1) previous = childs.get(index - 2).getSize().getY();

            val x = index % 2 == 0 ? 0 : size.getX() + 20;
            val y = index > 1 ? (previous + 20) * index / 2 : 0;
            quest.setOffset(new V3(x, y));

            double totalY = 0;
            double previousY;
            for (int i = 0; i < getChildCount(); i++) {
                previousY = childs.get(i).getSize().getY();
                if (i % 2 == 0) totalY += previousY;
            }

            getSize().setY(totalY);
        }
    }

}
