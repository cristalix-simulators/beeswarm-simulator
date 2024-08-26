package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Scheduler(period = 10)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GuideMarkerTask implements Runnable, Listener {

    List<GuideNPC> guideNPCS;

    @Override
    public void run() {
        for (int i = 0; i < guideNPCS.size(); i++) {
            var guideNPC = guideNPCS.get(i);
            var npc = guideNPC.getNpc();
            var location = npc.getLocation();

            var marker = guideNPC.getMarker();
            var nearbyUuids = guideNPC.getNearbyPlayers();

            var players = location.getWorld().getNearbyEntities(location, 3, 3, 3).stream()
                    .filter(entity -> entity instanceof Player)
                    .map(entity -> (Player) entity)
                    .toList();
            for (var player : players) {
                if (UserUtil.getUser(player).getGuideIndex() == i ||
                        nearbyUuids.contains(player.getUniqueId()))
                    marker.hide(player);
            }

            var finalI = i;
            var entitiesUuids = players.stream()
                    .filter(player -> UserUtil.getUser(player).getGuideIndex() == finalI)
                    .map(Entity::getUniqueId).toList();
            var nearbyPlayers = nearbyUuids.stream()
                    .filter(uuid -> !entitiesUuids.contains(uuid))
                    .toList();
            for (var uuid : nearbyPlayers) {
                nearbyUuids.remove(uuid);
                var player = Bukkit.getPlayer(uuid);
                if (player != null && UserUtil.getUser(player).getGuideIndex() == finalI)
                    marker.show(player);
            }

            nearbyUuids.addAll(entitiesUuids);
        }
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        var uuid = event.getGamePlayer().getId();
        for (var guideNPC : guideNPCS)
            guideNPC.getNearbyPlayers().remove(uuid);
    }

}
