package dev.matswuuu.beeswarm.configuration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.textures.TexturesLoader;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.TextureManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfigurationManager implements Manager {

    private static final Path CONFIGURATION_PATH = Paths.get("beeswarm");

    JsonObject json;

    public ConfigurationManager() {
        try {
            val inputStream = Files.newInputStream(CONFIGURATION_PATH);
            val content = new BufferedReader(new InputStreamReader(inputStream))
                    .lines().collect(Collectors.joining("\n"));
            json = JsonParser.parseString(content).getAsJsonObject();
        } catch (Exception e) {
            json = new JsonObject();

            e.printStackTrace();

            try {
                Files.createFile(CONFIGURATION_PATH);
            } catch (IOException e1) {
                Enginex.sendChatMessage(I18N.BEESWARM_MOD_COULD_NOT_LOAD_CONFIGURATION_FILE);
                throw new RuntimeException(e1);
            }
        }
    }

    @SneakyThrows
    @Override
    public void disable() {
        val writer = new OutputStreamWriter(Files.newOutputStream(CONFIGURATION_PATH));
        writer.write(json.toString());
        writer.close();
    }

}
