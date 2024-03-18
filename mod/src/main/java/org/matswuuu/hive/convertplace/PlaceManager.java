package org.matswuuu.hive.convertplace;

import ru.cristalix.enginex.util.ModTransfer;

public class PlaceManager {
    public PlaceManager() {
        ModTransfer.registerChannel("bss:create_place", data ->
                new Place(
                        data.readDouble(),
                        data.readDouble(),
                        data.readDouble(),
                        data.readDouble(),
                        data.readDouble(),
                        data.readInt(),
                        data.readInt(),
                        data.readInt())
        );
    }
}
