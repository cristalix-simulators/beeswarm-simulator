package dev.matswuuu.beeswarm;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import net.lingala.zip4j.ZipFile;
import org.apache.commons.io.FileUtils;

import java.io.File;

@UtilityClass
public class EntityModelMover {

    private final File MODELS = new File("resources/model/entity");

    @SneakyThrows
    public void move() {
        var relative = System.getProperty("user.dir") + "/beeswarm-resourcepack-bundler/cache/minecraft/bedrock/entity";
        for (var file : FileUtils.listFiles(MODELS, new String[]{"zip", "model"}, true)) {
            var name = file.getName();
            FileUtils.copyFile(file, new File(relative, name));
        }
    }

}
