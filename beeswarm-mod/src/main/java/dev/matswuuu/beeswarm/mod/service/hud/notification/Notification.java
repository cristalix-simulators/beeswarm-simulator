package dev.matswuuu.beeswarm.mod.service.hud.notification;

import lombok.val;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.color.Color;

public class Notification extends Container {

    public Notification(String text, Color color) {
        val textElement = new Text(text);

        val progressBar = new ProgressBar(1, 0, color);
        progressBar.setTimer();
    }

}
