package dev.matswuuu.beeswarm;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FileUtils;

import java.io.*;
import java.net.URI;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@UtilityClass
@SuppressWarnings("all")
public class Main {

    @SneakyThrows
    private void itemFrame() {
        var blocks = new File("beeswarm-resourcepack-bundler/cache/minecraft/models/block");
        blocks.mkdirs();
        FileUtils.copyFile(new File("resources/models/block/item_frame.json"), new File(blocks, "item_frame.json"));
    }

    @SneakyThrows
    public static void main(String[] args) {
        var path = "resources/model";
        var in = new File(path);

        // rename previous
        try {
            FileUtils.cleanDirectory(new File("beeswarm-resourcepack-bundler/cache"));
        } catch (Exception ignored) {

        }

        var out = new File("beeswarm-resourcepack-bundler/cache/minecraft/mcpatcher/cit");
        var outPath = out.getPath();
        out.mkdirs();

        var gson = new GsonBuilder().setPrettyPrinting().create();

        // lawnmower
        var lawnmowerDir = new File("resources/model/lawnmower");
        for (var file : lawnmowerDir.listFiles()) {
            FileUtils.copyFile(file, new File(out, file.getName()));

            var lawnmowerProperties = new Properties(){{
                setProperty("type", "item");
                setProperty("items", "clay_ball");
                setProperty("texture", "lawnmower_texture");
                setProperty("model", "lawnmower.json");
                setProperty("nbt.beeswarm", "lawnmower");
            }};
            writeProperties(outPath, "lawnmower", lawnmowerProperties);
        }

        itemFrame();

//        for (var file : FileUtils.listFiles(new File("resources/textures"), new String[]{"png", "jpg"}, true)) {
//            var o = new File("beeswarm-resourcepack-bundler/cache/minecraft/textures", file.getName());
//            if (o.exists()) {
//                throw new IllegalStateException("File %s already exists. Duplicate: %s".formatted(file.getName(), file));
//            }
//            FileUtils.copyFile(file, o);
//        }
//        for (var file : FileUtils.listFiles(new File("resources/model/item"), new String[]{"png", "jpg"}, true)) {
//            var o = new File("beeswarm-resourcepack-bundler/cache/minecraft/textures", file.getName());
//            if (o.exists()) {
//                continue;
//            }
//            FileUtils.copyFile(file, o);
//        }

        // create hive slots
        FileUtils.copyFile(new File("resources/model/hiveslot/empty_hive_slot.json"), new File(out, "empty_hive_slot.json"));
        FileUtils.copyFile(new File("resources/model/hiveslot/empty_hive_slot.png"), new File(out, "empty_hive_slot.png"));
        var emptyProperties = new Properties(){{
            setProperty("type", "item");
            setProperty("items", "clay_ball");
            setProperty("model", "empty_hive_slot.json");
            setProperty("nbt.beeswarm", "empty-hive-slot");
        }};
        writeProperties(outPath, "empty_hive_slot", emptyProperties);

        for (var iconFile : new File("./resources/hiveslot").listFiles()) {
            var name = iconFile.getName().replace(".png", "").toLowerCase();
            var bee = name.replace("_icon", "");
            FileUtils.copyFile(iconFile, new File(out, iconFile.getName()));

            FileUtils.copyFile(new File("resources/model/hiveslot/hive_slot.json"), new File(out, bee + "_hive_slot.json"));
            FileUtils.copyFile(new File("resources/model/hiveslot/gifted_hive_slot.json"), new File(out, bee + "_gifted_hive_slot.json"));

            var hiveSlotFile = new File(out, bee + "_hive_slot.json");
            JsonObject hiveSlotJson = gson.fromJson(
                    new JsonReader(new FileReader(hiveSlotFile)), JsonObject.class);
            hiveSlotJson.get("textures").getAsJsonObject().addProperty("0", "./" + name);

            var writer = new FileWriter(hiveSlotFile);
            writer.write(hiveSlotJson.toString());
            writer.flush();
            writer.close();

            var basicProperties = new Properties(){{
                setProperty("type", "item");
                setProperty("items", "clay_ball");
                setProperty("texture", name);
                setProperty("model", bee + "_hive_slot.json");
                setProperty("nbt.beeswarm", bee + "-hive-slot");
            }};
            writeProperties(outPath, bee + "_hive_slot", basicProperties);

            var giftedHiveSlotFile = new File(out, bee + "_gifted_hive_slot.json");
            JsonObject giftedHiveSlotJson = gson.fromJson(
            new JsonReader(new FileReader(giftedHiveSlotFile)), JsonObject.class);
            giftedHiveSlotJson.get("textures").getAsJsonObject().addProperty("0", "./" + name);

            var writer2 = new FileWriter(giftedHiveSlotFile);
            writer2.write(giftedHiveSlotJson.toString());
            writer2.flush();
            writer2.close();

            var giftedProperties = new Properties();
            giftedProperties.setProperty("type", "item");
            giftedProperties.setProperty("matchItems", "clay_ball");
            giftedProperties.setProperty("texture", name);
            giftedProperties.setProperty("model", bee + "_gifted_hive_slot.json");
            giftedProperties.setProperty("nbt.beeswarm", bee + "-gifted-hive-slot");
            writeProperties(outPath, bee + "_gifted_hive_slot", giftedProperties);
        }

        // create properties
        var files = FileUtils.listFiles(in, new String[]{"png"}, true);
        files.addAll(FileUtils.listFiles(new File("resources/textures/item"), new String[]{"png"}, true));
        files.addAll(FileUtils.listFiles(new File("resources/textures/effect"), new String[]{"png"}, true));
        files.addAll(FileUtils.listFiles(new File("resources/textures/blocks"), new String[]{"png"}, true));
        files.addAll(FileUtils.listFiles(new File("resources/model/item/sprinkler"), new String[]{"json"}, true));
        for (var file : files) {
            var name = file.getName().replace(".json", "").replace(".png", "").toLowerCase();
            if (name.contains("layer") || name.contains("hive_slot") || name.contains("lawnmower")) continue;

            FileUtils.copyFile(file, new File(out, file.getName()));

            var properties = new Properties();


            var items = "clay_ball";
            var filePath = file.getPath();

            if (filePath.contains("textures/item/tool")) continue;

            if (filePath.contains("armor")) {
                if (filePath.contains("hat")) items = "chainmail_helmet";
                else if (filePath.contains("belt")) items = "chainmail_leggings";
                else if (filePath.contains("bag")) items = "chainmail_chestplate";
                else if (filePath.contains("boots")) items = "chainmail_boots";

                var layer = name + "_layer";
                var armorProperties = new Properties();
                armorProperties.setProperty("type", "armor");
                armorProperties.setProperty("items", items);
                armorProperties.setProperty("texture.chainmail_layer_1", layer);
                armorProperties.setProperty("texture.chainmail_layer_2", layer);
                armorProperties.setProperty("texture.chainmail_layer_1_overlay", layer);
                armorProperties.setProperty("nbt.beeswarm", name);

                writeProperties(file.getParent(), name + "_layer", armorProperties);
            } else if (filePath.contains("tool")) {
                items = "wooden_shovel";

                var model = new File(file.getParent(), file.getName().replace("png", "json"));
                if (model.exists()) {
                    properties.setProperty("model", name + ".json");
                }
            } else if (filePath.contains("model")) {
                if (new File(file.getParent(), file.getName().replace("png", "json")).exists())
                    properties.setProperty("model", name + ".json");
            } else if (filePath.contains("block")) {
                var blocks = new File("beeswarm-resourcepack-bundler/cache/minecraft/textures/blocks");
                blocks.mkdirs();
                FileUtils.copyFile(file, new File(blocks, file.getName()));
                continue;
            }

            properties.setProperty("type", "item");
            properties.setProperty("items", items);
            properties.setProperty("texture", name);
            properties.setProperty("nbt.beeswarm", name);

            var mcMeta = new File(file.getParent(), name + ".png.mcmeta");
            if (mcMeta.exists()) FileUtils.copyFile(mcMeta, new File(outPath, mcMeta.getName()));

            writeProperties(outPath, name, properties);
        }

        TokenModelBundler.bundle();
        EntityModelMover.move();

        // input
        for (var f : FileUtils.listFiles(in, null, true))
            FileUtils.copyFile(f, new File(out, f.getName()));

        // zip
        var zipOut = new File("beeswarm-resourcepack-bundler/out/resource-pack-0.0.1.zip");
        zip(new File("beeswarm-resourcepack-bundler/cache"), "assets", zipOut);

        // configs (pack.mcmeta, pack.png)
        var uri = URI.create("jar:" + zipOut.toPath().toUri());
        var env = Map.of("create", "true");
        try (var fs = FileSystems.newFileSystem(uri, env)) {
            for (var f : FileUtils.listFiles(new File("beeswarm-resourcepack-bundler/other"), null, true))
                Files.write(fs.getPath(f.getName()), Files.readAllBytes(f.toPath()), StandardOpenOption.CREATE);
        }

        var propertiesFiles = FileUtils.listFiles(in, new String[]{"properties"}, true);
        propertiesFiles.addAll(FileUtils.listFiles(new File("resources/textures/effect"), new String[]{"properties"}, true));
        propertiesFiles.addAll(FileUtils.listFiles(new File("resources/textures/blocks"), new String[]{"properties"}, true));
        for (var file : propertiesFiles)
            file.delete();

        var hash = DigestUtils.sha1Hex(new FileInputStream(zipOut));
        System.out.println("Hash for resourcepack: " + hash);
    }

    @SneakyThrows
    public void writeProperties(String parent, String name, Properties properties) {
        var propertiesFile = new File(parent, name + ".properties");
        propertiesFile.createNewFile();

        var os = new FileOutputStream(propertiesFile);
        properties.store(os, "properties");
        os.close();
    }

    @SneakyThrows
    public void zip(File f, String fileName, File out) {
        FileUtils.createParentDirectories(out);

        try (var fos = new FileOutputStream(out);
             var zipOut = new ZipOutputStream(fos)) {
            zip(f, fileName, zipOut);
        }
    }

    @SneakyThrows
    public void zip(File input, String fileName, ZipOutputStream zipOut) {
        if (input.isDirectory()) {
            zipOut.putNextEntry(new ZipEntry(fileName.endsWith("/") ? fileName : fileName + "/"));
            zipOut.closeEntry();

            for (var childFile : input.listFiles())
                zip(childFile, fileName + "/" + childFile.getName(), zipOut);

            return;
        }

        try (var fis = new FileInputStream(input)) {
            var zipEntry = new ZipEntry(fileName);
            zipOut.putNextEntry(zipEntry);

            var bytes = new byte[1024];
            int length;
            while ((length = fis.read(bytes)) >= 0)
                zipOut.write(bytes, 0, length);
        }
    }

}