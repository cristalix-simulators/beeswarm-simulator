package dev.matswuuu.beeswarm.item.special.sprout;

import dev.matswuuu.beeswarm.item.special.sprout.data.Sprout;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties("sprout")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SproutConfiguration {

    GameWorldService gameWorldService;

    @NonFinal
    List<Sprout> list;

    @Bean
    public Map<String, Sprout> sprouts() {
        for (var sprout : list) {
            AxisAlignedBB bb = gameWorldService.getUniqueBoundingBox(sprout.getName());
            var mid = bb.getCenter();
            mid.setY(bb.getMinY());

            sprout.setBlocks(bb.getBlocks());
            sprout.setMid(mid);
        }

        return list.stream().collect(Collectors.toMap(Sprout::getName, v -> v));
    }

}
