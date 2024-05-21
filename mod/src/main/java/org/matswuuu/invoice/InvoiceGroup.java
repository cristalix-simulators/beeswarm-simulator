package org.matswuuu.invoice;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Flex;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceGroup extends Container {

    GridLayout grid = new GridLayout(LayoutPriority.HORIZONTAL, 2, 0);

    public InvoiceGroup(String groupName) {
        grid.setPos(new V3(0, 50));

        val text = new Text(groupName)
                .setScale(new V3(1.2, 1.2))
                .setOriginAndAlign(Relative.TOP);

        setSize(new V3(800, 400));
        addChild(grid, text);
    }

    public void addInvoice(InvoiceElement invoice) {
        grid.addChild(invoice);
    }

}
