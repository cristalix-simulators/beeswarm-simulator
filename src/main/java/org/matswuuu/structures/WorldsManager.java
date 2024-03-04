package org.matswuuu.structures;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.val;
import org.matswuuu.GsonManager;
import org.matswuuu.annotations.Manager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Manager
@Singleton
public final class WorldsManager {
    private final GsonManager gsonManager;
    private final Map<String, LocationWorld> worlds = new HashMap<>();

    @Inject
    public WorldsManager(GsonManager gsonManager) {
        this.gsonManager = gsonManager;

        try (val reader = Files.newBufferedReader(Path.of("worlds.json"),
                StandardCharsets.UTF_8)) {

            JsonParser parser = new JsonParser();
            JsonElement tree = parser.parse(reader);
        } catch (IOException ignore) {}


        val locationWorlds = gsonManager.fromJson("worlds.json", LocationWorld.class);
        for (val l : locationWorlds) {

        }
    }
}
