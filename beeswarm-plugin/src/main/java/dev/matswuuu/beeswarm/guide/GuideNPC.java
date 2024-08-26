package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.marker.WorldMarker;
import ru.cristalix.wada.module.npc.Npc;
import ru.cristalix.wada.util.Color;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GuideNPC {

    Npc npc;
    WorldMarker marker;
    Set<UUID> nearbyPlayers = new HashSet<>();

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
                Utils.getPngStorageUrl("entity/other/guide-skin"),
                true,
                dialogue::send
        );
        this.marker = new WorldMarker(location.clone().add(0, 2.45, 0), "\uE432", Color.YELLOW);
    }

}
