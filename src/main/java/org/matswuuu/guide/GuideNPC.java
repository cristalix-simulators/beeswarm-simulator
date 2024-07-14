package org.matswuuu.guide;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.event.user.guide.PlayerStartNextGuideStageEvent;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.dialog.Dialog;
import ru.cristalix.wada.module.npc.Npc;
import ru.cristalix.wada.module.patharrows.PathArrow;
import ru.cristalix.wada.util.Color;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuideNPC {

    Npc npc;
    PathArrow path;

    public GuideNPC(List<String> dialogues, Location location) {
        var dialogBuilder = Wada.get().getDialogModule().dialogBuilder()
                .title("beeswarm.npc.guide.name")
                .focused(true)
                .timeOut(0)
                .closeOnEsc(true)
                .onAnswer(p -> new PlayerStartNextGuideStageEvent(p, 0).callEvent())
                .addDialog(dialogues.getFirst());
        dialogues.removeFirst();
        for (var v : dialogues)
            dialogBuilder.addDialogAfterClick(v);

        var dialogue = dialogBuilder.build();
        this.npc = Wada.get().getNpcModule().createNpc(
                location,
                "beeswarm.npc.guide.name",
                "",
                true,
                dialogue::send
        );
        this.path = new PathArrow(location, Color.YELLOW);
    }

}
