package dev.matswuuu.beeswarm;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@UtilityClass
public class TokenModelBundler {

    private final File IMAGE_PATH = new File("resources/textures/effect/ability");
    private final File MODEL_ANIMATION = new File("resources/model/token/model.animation");
    private final File MODEL_JSON = new File("resources/model/token/model.json");

    @SneakyThrows
    public void bundle() {
        var images = FileUtils.listFiles(IMAGE_PATH, null, true);
        for (var image : images) {
            var name = image.getName();
            name = name.substring(0, name.lastIndexOf('.'));

            var tmp = Files.createTempDirectory("rp-%s".formatted(name));
            FileUtils.copyFile(image, tmp.resolve("texture.png").toFile());
            FileUtils.copyFile(MODEL_ANIMATION, tmp.resolve("model.animation").toFile());
            FileUtils.copyFile(MODEL_JSON, tmp.resolve("model.json").toFile());

            var out = new File("beeswarm-resourcepack-bundler/cache/beeswarm/model/token/", "%s.model".formatted(name));
            Main.zip(tmp.toFile(), name, out);
        }
    }

}
