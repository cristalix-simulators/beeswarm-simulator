package dev.matswuuu.beeswarm.launcher;

import dev.matswuuu.beeswarm.launcher.configuration.Configuration;
import dev.matswuuu.beeswarm.launcher.configuration.Environment;
import dev.matswuuu.beeswarm.launcher.configuration.Realm;
import dev.matswuuu.beeswarm.launcher.util.GsonSerializer;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import java.io.File;
import java.io.FileReader;

@UtilityClass
public class ConfigurationLoader {

    @SneakyThrows
    public Configuration loadConfiguration(String configFile) {
        Environment.registerTypeAdapter();
        Realm.registerTypeAdapter();

        var file = new File(configFile);
        if (file.exists())
            return GsonSerializer.fromJson(new FileReader(file), Configuration.class);
        else
            throw new RuntimeException("config.json not found");
    }

}
