package dev.matswuuu.beeswarm.utils;

import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

@UtilityClass
public class RandomUtil {

    private static final Random RANDOM = new Random();

    public <T> T getRandomElement(List<T> list) {
        return list.get(RANDOM.nextInt(list.size()));
    }

    public <T> T getRandomElement(Collection<T> collection) {
        collection = collection instanceof List<T> ? collection : new ArrayList<>(collection);
        return getRandomElement((List<T>) collection);
    }

    public <T> T getRandomElement(T[] array) {
        return array[RANDOM.nextInt(array.length)];
    }

}
