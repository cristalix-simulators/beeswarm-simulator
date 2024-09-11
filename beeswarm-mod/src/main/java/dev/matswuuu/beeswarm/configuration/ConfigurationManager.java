package dev.matswuuu.beeswarm.configuration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.mod.module.Manager;
import jdk.jpackage.internal.Log;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.checkerframework.checker.units.qual.C;
import ru.cristalix.enginex.Enginex;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfigurationManager implements Manager {

    private static final Path CONFIGURATION_PATH = Paths.get("beeswarm");

    JsonObject json;

    public ConfigurationManager() {
        try {
            val inputStream = Files.newInputStream(CONFIGURATION_PATH);
            val content = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
            json = JsonParser.parseString(content).getAsJsonObject();
        } catch (Exception e) {
            json = new JsonObject();

            e.printStackTrace();

            try {
                if (Files.exists(CONFIGURATION_PATH)) Files.delete(CONFIGURATION_PATH);
            } catch (IOException e1) {
                Enginex.sendChatMessage(I18N.BEESWARM_MOD_COULD_NOT_LOAD_CONFIGURATION_FILE);
                e1.printStackTrace();
            }
        }
    }

    @Override
    public void disable() {
        try {
            if (!Files.exists(CONFIGURATION_PATH)) Files.createFile(CONFIGURATION_PATH);

            val writer = new OutputStreamWriter(
                    Files.newOutputStream(CONFIGURATION_PATH), StandardCharsets.UTF_8);
            writer.write(json.toString());
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
