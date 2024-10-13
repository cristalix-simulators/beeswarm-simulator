package dev.matswuuu.beeswarm.mod.configuration;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.checkerframework.checker.units.qual.C;
import ru.cristalix.enginex.Enginex;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConfigurationManager implements Manager {

    private static final Path CONFIGURATION_PATH = Paths.get("beeswarm.json");
    private static final Gson gson = new Gson();

    JsonObject json;

    public ConfigurationManager() {
        if (Files.exists(CONFIGURATION_PATH)) {
            try {
                val lines = Files.readAllLines(CONFIGURATION_PATH);
                json = gson.fromJson(lines.get(0), JsonObject.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            json = new JsonObject();
        }
    }

    @Override
    public void disable() {
        try {
            if (!Files.exists(CONFIGURATION_PATH)) Files.createFile(CONFIGURATION_PATH);
            val stringJson = gson.toJson(json);
            Files.write(CONFIGURATION_PATH, stringJson.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
