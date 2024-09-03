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

import javax.security.auth.login.Configuration;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfigurationManager implements Manager {

    private static final Path CONFIGURATION_PATH = Paths.get("configuration/beeswarm.json");

    JsonObject json;

    @SneakyThrows
    @Override
    public void initialize() {
        val configurationFile = CONFIGURATION_PATH.toFile();

        if (configurationFile.exists()) {
            val reader = new InputStreamReader(Files.newInputStream(CONFIGURATION_PATH));
            val content = new BufferedReader(reader)
                    .lines().collect(Collectors.joining("\n"));
            json = JsonParser.parseString(content).getAsJsonObject();
        } else {
            json = new JsonObject();

            if (!configurationFile.createNewFile())
                Enginex.sendChatMessage(I18N.BEESWARM_MOD_);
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
