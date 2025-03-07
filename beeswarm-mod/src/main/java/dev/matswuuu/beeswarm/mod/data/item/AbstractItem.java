package dev.matswuuu.beeswarm.mod.data.item;

import dev.matswuuu.beeswarm.I18NPattern;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Data
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractItem {

    String name;
    List<String> characteristics;

    @NonFinal
    long amount;

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
    }

    public String getDescription() {
        return String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, name);
    }

}
