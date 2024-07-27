package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.game.world.converter.StringToLocationConverter;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GuideManager implements Listener {

    List<GuideNPC> guideNPCS;

    @EventHandler
    public void onUserStartNextGuideStage(PlayerStartNextGuideStageEvent event) {
        var player = event.getPlayer();
        var user = UserUtil.getUser(player);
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

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        start(user.getPlayer(), user.getGuideIndex());
    }

}
