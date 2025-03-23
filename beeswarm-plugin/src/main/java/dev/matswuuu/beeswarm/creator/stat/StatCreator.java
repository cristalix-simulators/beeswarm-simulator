package dev.matswuuu.beeswarm.creator.stat;

import dev.matswuuu.beeswarm.user.data.Stat;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

public interface StatCreator {

    Collection<Stat> createStats();

}
