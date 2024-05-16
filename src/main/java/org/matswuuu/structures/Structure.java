package org.matswuuu.structures;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.dialog.Dialog;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class Structure {

    UUID uuid = UUID.randomUUID();
    String localizedName;
    Location location;
    long cooldown;
    BaseAnswer answer;
    String information;
    String dialogueText;

    protected Structure(String localizedName, Location location, long cooldown, TimeUnit timeUnit,
                        BaseAnswer answer, String information, String dialogueText) {
        this.localizedName = localizedName;
        this.location = location;
        this.cooldown = timeUnit.toMillis(cooldown);
        this.answer = answer;
        this.information = information;
        this.dialogueText = dialogueText;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum BaseAnswer {
        START("beeswarm.structure.answer.start"),
        USE("beeswarm.structure.answer.use");

        String text;
    }

}
