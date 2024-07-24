package dev.matswuuu.beeswarm.screen.donate;

import dev.matswuuu.beeswarm.screen.donate.element.AbstractInvoiceElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.AbstractLayout;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceGroup extends Container {

    @Getter
    int priority;
    AbstractLayout layout;

    public InvoiceGroup(String groupName, int priority, AbstractLayout layout) {
        this.priority = priority;
        this.layout = layout;

        val text = new Text(groupName)
                .setScale(new V3(1.2, 1.2))
                .setOriginAndAlign(Relative.TOP);

        layout.setPos(new V3(0, 5)).setOriginAndAlign(Relative.CENTER);

        setSize(new V3(950, 0));
        addChild(text, layout);
    }

    public void addInvoices(List<AbstractInvoiceElement> elements) {
        for (val e : elements)
            layout.addChild(e);

        setSize(new V3(950, layout.getSize().getY() + 100));
    }

}
