package dev.matswuuu.beeswarm;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import net.lingala.zip4j.ZipFile;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.filefilter.DirectoryFileFilter;
import org.apache.commons.io.filefilter.IOFileFilter;

import java.io.File;

@UtilityClass
public class EntityModelMover {

    private final File MODELS = new File("resources/model/entity");

    @SneakyThrows
    public void move() {
        var relative = System.getProperty("user.dir") + "/beeswarm-resourcepack-bundler/cache/minecraft/bedrock/entity";

        var dirs = FileUtils.listFilesAndDirs(MODELS, DirectoryFileFilter.INSTANCE, null);
        for (var dir : dirs) {
            var name = dir.getName();
            var out = new File(relative, "%s.zip".formatted(name));
            FileUtils.createParentDirectories(out);

            var model = new File(dir, "model.json");
            if (!model.exists()) continue;

            try (var zip = new ZipFile(out)) {
                zip.addFile(new File(dir, "model.json"));
                zip.addFile(new File(dir, "model.animation"));
                zip.addFile(new File(dir, "texture.png"));
            }
        }
    }

}
