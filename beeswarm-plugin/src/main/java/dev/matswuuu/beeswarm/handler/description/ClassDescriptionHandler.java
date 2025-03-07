package dev.matswuuu.beeswarm.handler.description;

import java.util.Collection;
import java.util.Objects;

public interface ClassDescriptionHandler<S> extends DescriptionHandler<S> {

    @Override
    default boolean match(Object key) {
        return key instanceof String && getTargetKeys().contains(key);
    }

    default Collection<String> getTargetKeys() {
        return getTargets().stream()
                .map(Class::getCanonicalName)
                .toList();
    }

    Collection<Class<?>> getTargets();

}
