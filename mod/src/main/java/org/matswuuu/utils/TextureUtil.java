package org.matswuuu.utils;

import com.google.gson.JsonElement;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.CompletableFuture;

@UtilityClass
public class TextureUtil {

    private final Path TEXTURES_PATH = Paths.get("cache/textures/");

    public void loadTextures(JsonElement json) {
        val jsonObject = json.getAsJsonObject();
        val renderEngine = Enginex.getClientApi().renderEngine();
        val minecraft = Enginex.getMinecraft();

        val name = jsonObject.get("name").getAsString();
        val url = jsonObject.get("url").getAsString();
        val hash = jsonObject.get("hash").getAsString();

        CompletableFuture.runAsync(() -> {
            val image = loadImage(url, hash);
            val texture = renderEngine.newImageTexture(image, false, false);
            minecraft.execute(() ->
                    renderEngine.loadTexture(ResourceLocation.of(name), texture));
        });

    }

    @SneakyThrows
    private BufferedImage loadImage(String url, String hash) {
        BufferedImage image;
        val imagePath = TEXTURES_PATH.resolve(hash);

        try {
            Files.createDirectories(TEXTURES_PATH);
            val inputStream = Files.newInputStream(imagePath);
            image = ImageIO.read(inputStream);
        } catch (IOException e) {
            try (val inputStream = new URL(url).openStream()) {
                val bytesOutput = new ByteArrayOutputStream();
                val byteChunk = new byte[16384];

                int n;
                while ((n = inputStream.read(byteChunk)) > 0)
                    bytesOutput.write(byteChunk, 0, n);

                Files.write(imagePath, bytesOutput.toByteArray(),
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                image = ImageIO.read(new ByteArrayInputStream(bytesOutput.toByteArray()));
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }

        return image;
    }

}
