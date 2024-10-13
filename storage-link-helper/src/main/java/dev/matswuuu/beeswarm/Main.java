package dev.matswuuu.beeswarm;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.SneakyThrows;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Collectors;

public class Main {

    @SneakyThrows
    public static void main(String[] args) {
        var files = FileUtils.listFiles(new File("resources"), new String[]{"png", "ogg"}, true);

        var storagePath = "https://storage.c7x.dev/matswuuu/beeswarm/";
        var gson = new GsonBuilder().setPrettyPrinting().create();
        var outJson = new JsonArray();

        /* ========================================================

                            ANIMATED TEXTURES:
                             - bear-morph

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
//      FOR WINDOWS:
//        exclude = exclude.stream()
//                .map(path -> path.replace("/", "\\"))
//                .collect(Collectors.toSet());

        for (var file : files) {
            var obj = new JsonObject();
            var isExcluded = exclude.stream().anyMatch(p -> file.getPath().contains(p));
            if (isExcluded) continue;

            var path = file.getPath();
            path = path.replace("resources/", "").replace("\\", "/");

            obj.addProperty("name", file.getName().replace(".png", ""));
            obj.addProperty("url", storagePath + path);
            obj.addProperty("hash", DigestUtils.sha1Hex(new FileInputStream(file)));

            outJson.add(obj);
        }

        var outputStream = new FileOutputStream("storage-link-helper/out.json");
        IOUtils.write(gson.toJson(outJson), outputStream, StandardCharsets.UTF_8);
    }

}