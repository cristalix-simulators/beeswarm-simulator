package dev.matswuuu.beeswarm.hud.effects;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.*;

import java.util.HashMap;
import java.util.Map;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectContainer {

    final Map<String, EffectData> similar = new HashMap<>();
    final String texture;

    Text text;
    ProgressBar progressBar;
    AbstractElement bgRectangle;

    long start;
    long end;

    public EffectContainer(String texture, Text text, ProgressBar progressBar, AbstractElement bgRectangle) {
        this.texture = texture;
        this.text = text;
        this.progressBar = progressBar;
        this.bgRectangle = bgRectangle;
    }

    private void updateText() {
        val amount = similar.values().stream().mapToInt(EffectData::getAmount).sum();
        text.setValue(String.valueOf(amount));
    }

    public void add(String name, int amount, long start, long end) {
        similar.put(name, new EffectData(amount, start, end));
        updateText();

        progressBar.setTimer(start, end);
    }

    public void remove(String name) {
        similar.remove(name);
        updateText();
    }

    @Data
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    private static class EffectData {

        int amount;
        long start;
        long end;

    }

}