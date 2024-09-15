package dev.matswuuu.beeswarm.screen.donate;

import dev.matswuuu.beeswarm.screen.donate.element.AbstractDonateElement;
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
                .setScale(1.24)
                .setOriginAndAlign(Relative.TOP);

        val layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, groupType.getColumns(), elements.size() == 2 ? 24 : 14)
                .setPos(new V3(0, 44))
                .addChild(
                        elements.stream()
                                .map(AbstractDonateElement::getBackgroundElement)
                                .toArray(AbstractElement[]::new)
                );

        setSize(new V3(760, 44 + layout.getSize().getY()));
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
