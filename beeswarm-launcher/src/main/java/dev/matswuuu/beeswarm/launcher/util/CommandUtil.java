package dev.matswuuu.beeswarm.launcher.util;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

@UtilityClass
public class CommandUtil {

    @SneakyThrows
    public void execute(String... cmd) {
        Runtime.getRuntime().exec(cmd);
    }

}
