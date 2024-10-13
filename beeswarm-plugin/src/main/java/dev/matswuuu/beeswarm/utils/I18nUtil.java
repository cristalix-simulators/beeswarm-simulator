package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;

@UtilityClass
public class I18nUtil {

    public String join(String beforeKey, String delimiterKey,
                       Iterable<? extends CharSequence> iterable) {
        var args = new ArrayList<>();
        var iterator = iterable.iterator();

        while (iterator.hasNext()) {
            var value = iterator.next();
            var before = beforeKey.isEmpty() ? value : I18n.of(beforeKey, value);
            args.add(iterator.hasNext() ? I18n.of(delimiterKey, before) : before);
        }

        return I18n.of(I18N.BEESWARM_UTIL_KEYS, args.toArray());
    }

    public String join(String beforeKey, Iterable<? extends CharSequence> iterable) {
        return join(beforeKey, I18N.BEESWARM_UTIL_JOIN, iterable);
    }

    public String join(Iterable<? extends CharSequence> iterable) {
        return join("", iterable);
    }

}
