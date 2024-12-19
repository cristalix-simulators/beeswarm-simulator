package dev.matswuuu.beeswarm.creator.stat;

import dev.matswuuu.beeswarm.user.data.Stat;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

public interface StatCreator {

    default Map<String, Stat> createStatNameMap() {
        return createStats().stream()
                .collect(Collectors.toMap(Stat::getName, v -> v));
    }

    Collection<Stat> createStats();

}
