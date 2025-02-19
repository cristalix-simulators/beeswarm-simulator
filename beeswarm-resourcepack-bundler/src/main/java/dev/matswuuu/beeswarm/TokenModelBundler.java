package dev.matswuuu.beeswarm;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import net.lingala.zip4j.ZipFile;
import org.apache.commons.io.FileUtils;

import java.io.File;

@UtilityClass
public class TokenModelBundler {

    private final File IMAGE_PATH = new File("resources/textures/effect/ability");
    private final File MODEL_ANIMATION = new File("resources/model/token/model.animation");
    private final File MODEL_JSON = new File("resources/model/token/model.json");

    @SneakyThrows
    public void bundle() {
        var relative = System.getProperty("user.dir") + "/beeswarm-resourcepack-bundler/cache/minecraft/bedrock/token";
        var images = FileUtils.listFiles(IMAGE_PATH, null, true);

        for (var image : images) {
            var name = image.getName();
            name = name.replace(".png", "");

//            var tmp = Files.createTempDirectory("rp-%s".formatted(name));
//            FileUtils.copyFile(image, tmp.resolve("texture.png").toFile());
//            FileUtils.copyFile(MODEL_ANIMATION, tmp.resolve("model.animation").toFile());
//            FileUtils.copyFile(MODEL_JSON, tmp.resolve("model.json").toFile());

            var out = new File(relative, "%s.zip".formatted(name));
            FileUtils.createParentDirectories(out);

            try (var zip = new ZipFile(out)) {
                zip.addFile(MODEL_ANIMATION);
                zip.addFile(MODEL_JSON);
                zip.addFile(image);
            }

//            Main.zip(tmp.toFile(), name, out);
//            out.renameTo(new File(relative, "%s.model".formatted(name)));
        }
    }

}
