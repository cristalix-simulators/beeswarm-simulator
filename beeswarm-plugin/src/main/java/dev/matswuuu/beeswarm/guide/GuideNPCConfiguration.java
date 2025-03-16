package dev.matswuuu.beeswarm.guide;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.guide.UserClickGuideNPCEvent;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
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

    private void setMarker(GuideNPC guideNPC, Location location) {
        var lastLocation = location.clone().add(0, 2.65, 0);
        var marker = new WorldMarker(lastLocation, "honey", Color.YELLOW);
        guideNPC.setMarker(marker);
    }

   private void setNpcEntity(GuideNPC guideNPC, Location location) {
       var npcEntity = Wada.get().getNpcModule().createNpc(
               location,
               I18N.BEESWARM_NPC_GUIDE_NAME,
               Utils.getPngStorageUrl("entity/other/guide-skin"),
               true,
               p -> new UserClickGuideNPCEvent(
                       GamePlayerUtil.getGamePlayer(p), npcs.indexOf(guideNPC)).callEvent()
       );
       guideNPC.setNpcEntity(npcEntity);
   }

   private void setPath(GuideNPC guideNPC, Location location) {
        var path = new PathArrow(location, Color.YELLOW);
        guideNPC.setArrow(path);
   }

    @Bean
    public List<GuideNPC> guideNPCS(GameWorldService gameWorldService) {
        for (var i = 0; i < npcs.size(); i++) {
            var guideNPC = npcs.get(i);
            var location = gameWorldService.getUniquePointLocation("guide-%s".formatted(i));
            setMarker(guideNPC, location);
            setNpcEntity(guideNPC, location);
            setPath(guideNPC, location);
        }

        return npcs;
    }

}
