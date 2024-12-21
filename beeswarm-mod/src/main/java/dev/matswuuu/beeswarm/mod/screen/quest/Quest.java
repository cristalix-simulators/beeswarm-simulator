package dev.matswuuu.beeswarm.mod.screen.quest;

import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Quest extends Mask {

    Map<String, QuestRequirement> requirements;

    public Quest(String localizedName, Collection<QuestRequirement> requirements) {
        this.requirements = requirements.stream()
                .collect(Collectors.toMap(QuestRequirement::getKey, v -> v));

        val nameText = new Text(localizedName)
                .setAutoSkip(300)
                .setScale(1.24)
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.TOP);
        val requirementsLayout = new GridLayout(LayoutPriority.VERTICAL, 4, 2, 8, 140)
                .setOriginAndAlign(Relative.TOP_LEFT)
                .addChild(ElementUtil.collectionToArray(requirements));
        val layout = new VerticalLayout(24)
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText, requirementsLayout);

        setSize(new V3(470, 24 +
                nameText.getSize().getY() * 1.32 +
                requirementsLayout.getSize().getY())
        );
        addChild(layout);
    }

}
