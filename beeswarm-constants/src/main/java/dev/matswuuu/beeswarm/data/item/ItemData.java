package dev.matswuuu.beeswarm.data.item;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Builder
@Value
public class ItemData {

    String name;
    String description;
    List<String> characteristics;
    long amount;
    ItemCategory category;

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
    }

}
