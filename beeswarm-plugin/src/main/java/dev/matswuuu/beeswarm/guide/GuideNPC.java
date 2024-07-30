package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.marker.WorldMarker;
import ru.cristalix.wada.module.npc.Npc;
import ru.cristalix.wada.module.patharrows.PathArrow;
import ru.cristalix.wada.util.Color;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuideNPC {

    Npc npc;
    WorldMarker marker;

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
        this.marker = new WorldMarker(location, "\uE432", Color.GREEN);
    }

}
