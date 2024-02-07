package org.matswuuu.bee;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.event.render.RenderTickPre;
import lombok.Getter;
import ru.cristalix.enginex.Enginex;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BeeManager {
    @Getter
    private static final HashMap<UUID, Bee> bees = new HashMap<>();
    @Getter
    private static int thirdView = 1;

    public static void initialize() {
        Enginex.registerEvent(RenderTickPre.class, event ->
                thirdView = (int) Enginex.getClientApi().settingsManager().getOptionValue("thirdPersonView")
        );

        Enginex.registerEvent(GameLoop.class, event -> {
            bees.values().forEach(Bee::move);
        });


    }
    public static void create(UUID uuid) {
        Bee bee = new Bee(uuid);

        bees.put(uuid, bee);
    }
}
