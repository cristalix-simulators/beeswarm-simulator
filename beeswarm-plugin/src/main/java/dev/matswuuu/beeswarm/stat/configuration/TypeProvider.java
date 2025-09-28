package dev.matswuuu.beeswarm.stat.configuration;

import java.util.Map;

public interface TypeProvider {

    Class<?> getType(Map<String, Object> properties);

}
