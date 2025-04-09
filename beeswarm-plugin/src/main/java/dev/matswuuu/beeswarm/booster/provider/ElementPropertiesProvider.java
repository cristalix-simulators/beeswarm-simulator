package dev.matswuuu.beeswarm.booster.provider;

import dev.matswuuu.beeswarm.booster.Booster;
import lombok.Value;
import ru.cristalix.wada.util.Color;

public interface ElementPropertiesProvider {

    ElementProperties getElementProperties(Booster booster);

    record ElementProperties(String text,
                             String emoji,
                             String description,
                             Color color) {

    }

}
