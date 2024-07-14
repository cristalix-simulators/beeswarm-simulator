package org.matswuuu.guide;

import dev.matswuuu.event.gameplayer.GamePlayerInitializeEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.guide.PlayerStartNextGuideStageEvent;
import org.matswuuu.user.data.User;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.patharrows.PathArrow;
import ru.cristalix.wada.util.Color;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GuideManager implements Listener {

    UserDataService userDataService;
    List<GuideNPC> guideNPCS;

    @EventHandler
    public void onUserStartNextGuideStage(PlayerStartNextGuideStageEvent event) {
        var player = event.getPlayer();
        var user = userDataService.getUser(player);
        var index = user.getGuideIndex();
        if (index == -1 || index != event.getIndex()) return;

        var previousNpc = guideNPCS.get(index);
        previousNpc.getPath().remove(player);
        previousNpc.getNpc().remove(player);

        var nextIndex = index + 1;
        var nextNpc = guideNPCS.get(nextIndex);
        user.setGuideIndex(nextNpc == null ? -1 : nextIndex);
        if (nextNpc != null) {
            nextNpc.getPath().send(player);
            nextNpc.getNpc().send(player);
        }
    }

    public void start(Player player, int index) {
        if (index == -1) return;

        var npc = guideNPCS.get(index);
        npc.getPath().send(player);
        npc.getNpc().send(player);
    }

    @EventHandler
    public void onGamePlayerJoin(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        start(user.getPlayer(), user.getGuideIndex());
    }

}
