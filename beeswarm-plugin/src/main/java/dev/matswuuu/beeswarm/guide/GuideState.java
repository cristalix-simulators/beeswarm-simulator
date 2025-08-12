package dev.matswuuu.beeswarm.guide;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuideState {

    // -1 if skipped or finished
    int index;
    boolean talked;
    // key - npc index + target info index
    Map<String, Integer> progressMap = new HashMap<>();

    public void setIndex(int index) {
        this.index = index;
        if (index == -1) {
            progressMap.clear();
        }
    }

}
