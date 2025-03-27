package dev.matswuuu.beeswarm.stat.provider;

import dev.matswuuu.beeswarm.stat.data.Stat;

import java.util.Collection;

public interface StatProvider {

    Collection<Stat> getStats();

}
