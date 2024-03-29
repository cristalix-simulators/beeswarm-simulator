package org.matswuuu.hive.bee.abilities.mark;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.ModTransfer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class MarkManager {
    long time;

    public MarkManager() {
        ModTransfer.registerChannel("bss:create_mark", this::createMark);
    }

    public void createMark(ModTransfer data) {
        // todo: create bb model
    }
}
