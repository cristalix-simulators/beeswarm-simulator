package dev.matswuuu.beeswarm.mod.screen.donate;

import dev.matswuuu.beeswarm.mod.screen.donate.element.AbstractDonateElement;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateGroup extends Container {

    List<AbstractDonateElement> elements;

    public DonateGroup(GroupType groupType, String groupName,
                       List<AbstractDonateElement> elements) {
        this.elements = elements;

        val groupNameText = new Text(groupName)
                .setScale(1.16)
                .setOriginAndAlign(Relative.TOP);

        val rows = elements.size() == 1 ? 1 : groupType.getColumns();
        val layout = new GridLayout(LayoutPriority.HORIZONTAL, -1, rows, 14)
                .setPos(new V3(0, 32))
                .setOriginAndAlign(Relative.TOP)
                .addChild(elements.stream()
                        .map(AbstractDonateElement::getBackgroundElement)
                        .toArray(AbstractElement[]::new));

        setSize(new V3(760, 32 + layout.getSize().getY()));
        addChild(groupNameText, layout);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum GroupType {
        SMALL(4),
        MEDIUM(2),
        LARGE(2);

        int columns;
    }

}
