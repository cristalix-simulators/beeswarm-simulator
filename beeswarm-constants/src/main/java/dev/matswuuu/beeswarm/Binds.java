package dev.matswuuu.beeswarm;

import lombok.experimental.UtilityClass;

import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class Binds {

    private static final Map<String, Integer> DEFAULT_BINDS = new HashMap<>();

    public static final String OPEN_QUESTS = registerBind("open-quests", 0x03); // 2

    public String registerBind(String id, int defaultKey) {
        DEFAULT_BINDS.put(id, defaultKey);
        return id;
    }

}
