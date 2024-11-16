package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.guide.UserClickGuideNPCEvent;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.marker.WorldMarker;
import ru.cristalix.wada.module.patharrows.PathArrow;
import ru.cristalix.wada.util.Color;

import java.util.ArrayList;
import java.util.List;

@DependsOn({"stringToLocationConverter", "wada"})
@ConfigurationProperties("guide")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuideNPCConfiguration {

    List<GuideNPC> npcs;

    private Location getLastLocation(GuideNPC guideNPC) {
        var locations = guideNPC.getPathLocations();
        return locations.lastEntry().getValue();
    }

    private void setMarker(GuideNPC guideNPC) {
        var lastLocation = getLastLocation(guideNPC).clone().add(0, 2.45, 0);
        var marker = new WorldMarker(lastLocation, "honey", Color.YELLOW);
        guideNPC.setMarker(marker);
    }

   private void setNpcEntity(GuideNPC guideNPC) {
       var npcEntity = Wada.get().getNpcModule().createNpc(
               getLastLocation(guideNPC),
               I18N.BEESWARM_NPC_GUIDE_NAME,
               Utils.getPngStorageUrl("entity/other/guide-skin"),
               true,
               p -> new UserClickGuideNPCEvent(
                       UserUtil.getUser(p), npcs.indexOf(guideNPC)).callEvent()
       );
       guideNPC.setNpcEntity(npcEntity);
   }

   private void setPath(GuideNPC previousNPC, GuideNPC guideNPC) {
       var arrows = new ArrayList<PathArrow>();
       var points = new ArrayList<>(guideNPC.getPathLocations().sequencedValues());

       var lastLoc = previousNPC == null ?
               points.removeFirst() :
               previousNPC.getPathLocations().lastEntry().getValue();
       for (var loc : points) {
           var arrow = new PathArrow(lastLoc, loc, Color.YELLOW);
           arrows.add(arrow);
           lastLoc = loc;
       }

       guideNPC.setArrows(arrows);
   }

    @Bean
    public List<GuideNPC> guideNPCS(GameWorldService gameWorldService) {
        var points = gameWorldService.getAllPoints("guide-path");
        for (var e : points.entrySet()) {
            var point = e.getKey();

            var args = point.getTag().split(" ");
            var npcIndex = Integer.parseInt(args[0]);
            var pathIndex = Integer.parseInt(args[1]);

            var v3 = point.getV3();
            var location = new Location(
                    e.getValue().getWorld(),
                    v3.getX() + 0.5,
                    v3.getY() + 0.05,
                    v3.getZ() + 0.5
            );

            npcs.get(npcIndex).addPathLocation(pathIndex, location);
        }

        GuideNPC previousNPC = null;
        for (var guideNPC : npcs) {
            setMarker(guideNPC);
            setNpcEntity(guideNPC);
            setPath(previousNPC, guideNPC);

            previousNPC = guideNPC;
        }

        return npcs;
    }

}
