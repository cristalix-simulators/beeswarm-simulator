package dev.matswuuu.beeswarm;

import lombok.experimental.UtilityClass;

@UtilityClass
public class BSS {

    public static final String NAMESPACE =
            System.getenv().getOrDefault("SPRUKKIT_SOCKET_NAMESPACE", "BSS");

}
