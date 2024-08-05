package dev.matswuuu.beeswarm.screen.donate;

import dev.matswuuu.beeswarm.screen.donate.element.AbstractDonateElement;
import dev.matswuuu.beeswarm.screen.donate.element.LargeDonateElement;
import dev.matswuuu.beeswarm.utils.ElementUtil;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateGroup extends Container {

    List<AbstractDonateElement> elements;

    public DonateGroup(GroupType groupType,
                       String groupName,
                       List<AbstractDonateElement> elements
    ) {
        this.elements = elements;

        val groupNameText = new Text(groupName)
                .setScale(1.24)
                .setOriginAndAlign(Relative.TOP);

        val layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, groupType.getColumns(), 24)
                .setPos(new V3(0, 22))
                .addChild(ElementUtil.collectionToArray(elements));

        setSize(new V3(760, 44 + layout.getSize().getY()));
        addChild(groupNameText, layout);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum GroupType {
        SMALL(4),
        LARGE(2);

        int columns;
    }

}
