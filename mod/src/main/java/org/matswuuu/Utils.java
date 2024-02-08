package org.matswuuu;

import ru.cristalix.enginex.util.ModTransfer;

public class Utils {
    public static void notice(String text) {
        new ModTransfer()
                .writeString(text)
                .send("beeswarm:notice");
    }
}
