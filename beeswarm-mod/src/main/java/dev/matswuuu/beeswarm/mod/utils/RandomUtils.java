package dev.matswuuu.beeswarm.mod.utils;

import lombok.experimental.UtilityClass;
import lombok.val;

import java.util.List;
import java.util.Random;

@UtilityClass
public class RandomUtils {

    public final Random _RANDOM = new Random();

    public boolean nextBoolean() {
        return _RANDOM.nextBoolean();
    }

    public byte[] nextBytes(int count) {
        val result = new byte[count];
        _RANDOM.nextBytes(result);
        return result;
    }

    public int nextInt(int startInclusive, int endExclusive) {
        return startInclusive == endExclusive ?
                startInclusive :
                startInclusive + _RANDOM.nextInt(endExclusive - startInclusive);
    }

    public int nextInt() {
        return nextInt(0, Integer.MAX_VALUE);
    }

    public long nextLong(long startInclusive, long endExclusive) {
        return startInclusive == endExclusive ?
                startInclusive :
                (long) nextDouble((double) startInclusive, (double) endExclusive);
    }

    public long nextLong() {
        return nextLong(0L, Long.MAX_VALUE);
    }

    public double nextDouble(double startInclusive, double endInclusive) {
        return startInclusive == endInclusive ?
                startInclusive :
                startInclusive + (endInclusive - startInclusive) * _RANDOM.nextDouble();
    }

    public double nextDouble() {
        return nextDouble(0D, Double.MAX_VALUE);
    }

    public float nextFloat(float startInclusive, float endInclusive) {
        return startInclusive == endInclusive ?
                startInclusive :
                startInclusive + (endInclusive - startInclusive) * _RANDOM.nextFloat();
    }

    public float nextFloat() {
        return nextFloat(0F, Float.MAX_VALUE);
    }

    public <T> T getRandomElement(List<T> list) {
        return list.get(_RANDOM.nextInt(list.size()));
    }

    public <T> T getRandomElement(T[] array) {
        return array[_RANDOM.nextInt(array.length)];
    }

}
