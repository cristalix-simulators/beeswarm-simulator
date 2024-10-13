package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.StaffGroups;
import ru.cristalix.core.permissions.StaffRoles;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.marker.WorldMarker;
import ru.cristalix.wada.util.Color;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GuideManager {

    List<GuideNPC> guideNPCS;

    @GenericEventHandler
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

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        start(event.getPlayer(), event.getGamePlayer().getGuideIndex());
    }

}
