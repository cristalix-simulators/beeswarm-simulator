package dev.matswuuu.beeswarm.structure;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class Structure {

    String id;
    String localizedName;
    Location location;
    long cooldown;
    BaseAnswer answer;
    String information;
    String dialogueText;

    protected Structure(String id, String localizedName, Location location,
                        long cooldown, TimeUnit timeUnit, BaseAnswer answer,
                        String information, String dialogueText) {
        this.id = id;
        this.localizedName = localizedName;
        this.location = location.add(0.5, 0, 0.5);
        this.cooldown = timeUnit.toMillis(cooldown);
        this.answer = answer;
        this.information = information;
        this.dialogueText = dialogueText;
    }

    protected Structure(String id, String localizedName, Location location,
                        BaseAnswer answer, String information, String dialogueText) {
        this(id, localizedName, location, 3, TimeUnit.SECONDS, answer, information, dialogueText);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum BaseAnswer {
        START("beeswarm.structure.answer.start"),
        USE("beeswarm.structure.answer.use"),
        OPEN("beeswarm.structure.answer.open");

        String text;
    }

}
