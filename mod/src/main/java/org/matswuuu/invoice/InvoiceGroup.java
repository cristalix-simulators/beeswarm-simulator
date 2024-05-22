package org.matswuuu.invoice;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.invoice.category.ItemInvoiceElement;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class InvoiceGroup extends Container {

    GridLayout layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 2, 20);

    public InvoiceGroup(InvoiceGroupType group) {
        layout.setPos(new V3(0, 50));

        val text = new Text(group.getName())
                .setScale(new V3(1.2, 1.2))
                .setOriginAndAlign(Relative.TOP);

        setSize(new V3(950, 400));
        addChild(layout, text);
    }

    public void addInvoice(ItemInvoiceElement invoice) {
        layout.addChild(invoice);
    }

}
