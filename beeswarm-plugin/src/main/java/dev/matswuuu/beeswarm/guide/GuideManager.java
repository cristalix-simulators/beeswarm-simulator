package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.beans.factory.annotation.Autowired;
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
        previousNpc.getMarker().hide(player);
        previousNpc.getNpc().remove(player);

        var nextIndex = index + 1;
        if (nextIndex == guideNPCS.size()) {
            user.setGuideIndex(-1);
            return;
        }

        user.setGuideIndex(nextIndex);
        var nextNpc = guideNPCS.get(nextIndex);
        nextNpc.getMarker().show(player);
        nextNpc.getNpc().send(player);
    }

    public void start(Player player, int index) {
        if (index == -1) return;

        var npc = guideNPCS.get(index);
        npc.getMarker().show(player);
        npc.getNpc().send(player);
    }

    // 2 метода фиксят отправку маркера
    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        start(user.getPlayer(), user.getGuideIndex());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        start(player, UserUtil.getUser(player).getGuideIndex());
    }

}
