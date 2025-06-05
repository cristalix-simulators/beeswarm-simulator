package dev.matswuuu.beeswarm.description.handler;

import java.util.List;

public interface DescriptionHandler<S> {

    boolean match(Object key);

    default String getDescription(S source) {
        return "null";
    }

    default List<String> getListDescription(S source) {
        return List.of(getDescription(source));
    }

}
