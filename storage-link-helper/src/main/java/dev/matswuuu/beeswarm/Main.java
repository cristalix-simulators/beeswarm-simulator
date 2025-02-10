package dev.matswuuu.beeswarm;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.SneakyThrows;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

public class Main {

    @SneakyThrows
    public static void main(String[] args) {
        var files = FileUtils.listFiles(new File("resources"), new String[]{"png", "ogg"}, true);

        var storagePath = "https://storage.c7x.dev/matswuuu/beeswarm/";
        var gson = new GsonBuilder().setPrettyPrinting().create();
        var outJson = new JsonArray();

        /* ========================================================

                            ANIMATED TEXTURES:

         ======================================================== */

        var exclude = Set.of(
                "resources/textures/blocks",
                "resources/textures/hiveslot",
                "resources/model/lawnmower",
                "resources/model/amulet",
                "resources/model/spike",

                "resources/model/item/tool/clippers/clippers.png",
                "resources/model/item/tool/rake/rake.png",
                "resources/model/item/tool/scissors/scissors.json",
                "resources/model/item/tool/vacuum/vacuum.png"
        );

        for (var file : files) {
            var obj = new JsonObject();
            var isExcluded = exclude.stream().anyMatch(p -> file.getPath().contains(p));
            if (isExcluded) continue;

            var path = file.getPath();
            path = path.replace("resources/", "").replace("\\", "/");

            String clazz;
            if (file.getName().endsWith("ogg")) clazz = "dev.matswuuu.sprukkit.mod.data.resource.sound.SoundResource";
            else clazz = "dev.matswuuu.sprukkit.mod.data.resource.texture.TextureResource";

            obj.addProperty("class", clazz);
            obj.addProperty("location", file.getName().replace(".png", ""));
            obj.addProperty("url", storagePath + path);

            outJson.add(obj);
        }

        var outputStream = new FileOutputStream("storage-link-helper/out.json");
        IOUtils.write(gson.toJson(outJson), outputStream, StandardCharsets.UTF_8);
    }

}