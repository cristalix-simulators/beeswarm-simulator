package dev.matswuuu.beeswarm.utils;

import lombok.experimental.UtilityClass;

import java.util.*;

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

    public <T> List<T> getRandomElements(Collection<T> collection, int amount) {
        var copy = new ArrayList<>(collection);
        Collections.shuffle(copy);
        return copy.subList(0, amount - 1);
    }

}
