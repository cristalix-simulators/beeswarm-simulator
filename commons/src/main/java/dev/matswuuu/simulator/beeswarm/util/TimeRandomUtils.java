package dev.matswuuu.simulator.beeswarm.util;

import lombok.experimental.UtilityClass;
import lombok.val;

import java.util.List;

@UtilityClass
public class TimeRandomUtils {

    public <T> T getElement(List<T> list) {
        val current = TimeUtil._3sec();
        val i = (int) (current % list.size());
        return list.get(Math.abs(i));
    }

    public <T> T getElement(List<T> list, int index) {
        val current = TimeUtil._3sec();
        val i = (int) ((current + index) % list.size());
        return list.get(Math.abs(i));
    }

}
