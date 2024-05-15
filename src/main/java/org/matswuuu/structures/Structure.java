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
    long cooldown;
    BaseAnswer answer;
    Dialog dialogue;

    protected Structure(String localizedName, Location location, long cooldown, TimeUnit timeUnit,
                        BaseAnswer answer, String information, String dialogueText) {
        this.answer = answer;
        this.cooldown = timeUnit.toMillis(cooldown);

        val dialogueModule = Wada.get().getDialogModule();

        val informationDialogue = dialogueModule.dialogBuilder()
                .title(localizedName)
                .addDialog(information)
                .build();

        dialogue = dialogueModule.dialogBuilder()
                .title(localizedName)
                .addDialog(dialogueText)
                .addAnswer("beeswarm.structure.findoutmore", informationDialogue::send)
                .build();

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name(localizedName)
                .location(location)
                .onPlayerRightClick(dialogue::send)
                .build();
        npcModule.addNpc(npc);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum BaseAnswer {
        START("beeswarm.structure.answer.start"),
        USE("beeswarm.structure.answer.use");

        String string;
    }

}
