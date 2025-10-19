package dev.matswuuu.beeswarm.guide;

import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;

import java.util.Objects;

@DependsOn("npcInitializer")
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmGuideService {

    Wada wada;

    @NonFinal
    FlexibleNPC npc;

    @PostConstruct
    public void init() {
        npc = (FlexibleNPC) wada.getWorldObjectManager().findObjectByKey(Guide.DEFAULT_NPC);
    }

    public void showDefault(Player player) {
        npc.addWhoCanView(player);
    }

    public void removeDefault(Player player) {
        npc.removeWhoCanView(player);
    }

}
