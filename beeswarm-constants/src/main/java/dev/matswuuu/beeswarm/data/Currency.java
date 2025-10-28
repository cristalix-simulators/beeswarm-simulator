package dev.matswuuu.beeswarm.data;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.util.Describable;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.beeswarm.util.NumberFormatter;
import dev.matswuuu.beeswarm.util.TypableObject;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Currency implements TypableObject, Describable {

    String name;
    double value;

    @Override
    public Class<?> getObjectClass(String objectType) {
        return Currency.class;
    }

    @Override
    public String getObjectType(Class<?> objectClass) {
        return "currency";
    }

    @Override
    public String getClassifier() {
        return "currency";
    }

    @Override
    public String getLocalizedName() {
        return String.format(I18NPattern.DATA_NAME, name);
    }

    @Override
    public List<List<String>> getCharacteristics() {
        val v = I18n.of(I18N.BEESWARM_DATA_CHARACTERISTICS_AMOUNT, NumberFormatter.simple(value));
        return Collections.singletonList(Collections.singletonList(v));
    }


}
