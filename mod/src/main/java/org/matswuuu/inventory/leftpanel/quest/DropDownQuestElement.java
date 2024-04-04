package org.matswuuu.inventory.leftpanel.quest;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DropDownQuestElement extends ProgressBar {
    public DropDownQuestElement(String textRequirement, int require, int completed) {
        val formattedCompleted = Utils.format(completed);
        val formattedRequire = Utils.format(require);

        setText(textRequirement + "\n" + formattedCompleted + "/" + formattedRequire);
        setSize(new V3(300, 40));
    }
}
