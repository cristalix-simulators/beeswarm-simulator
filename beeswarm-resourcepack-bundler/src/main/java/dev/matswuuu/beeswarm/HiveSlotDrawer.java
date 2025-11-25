package dev.matswuuu.beeswarm;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

@UtilityClass
public class HiveSlotDrawer {

    @SneakyThrows
    public void generate(String iconPath) {
        var baseImage = ImageIO.read(new File("resources/hiveslot/baby_icon.png"));
        var overlayImage = ImageIO.read(new File(iconPath));

        var x = 128 - 3 - 26; // x-coordinate
        var y = 3; // y-coordinate

        var size = 26;

        var g = baseImage.createGraphics();
        g.drawImage(overlayImage, x, y, size, size, null);
        g.dispose();

        ImageIO.write(baseImage, "png", new File("resources/hiveslot/zoutput.png"));

        System.out.println("Image overlay completed!");
    }

    public static void main(String[] args) {
        generate("resources/textures/beeicon/vector_icon.png");
    }

}
