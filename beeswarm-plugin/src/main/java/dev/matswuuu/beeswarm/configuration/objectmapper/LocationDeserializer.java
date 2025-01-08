package dev.matswuuu.beeswarm.configuration.objectmapper;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.boot.context.properties.ConfigurationPropertiesBinding;
import org.springframework.boot.jackson.JsonComponent;

import java.io.IOException;

@JsonComponent
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LocationDeserializer extends JsonDeserializer<Location> {

    GameWorldService gameWorldService;

    @Override
    public Location deserialize(JsonParser jsonParser,
                                DeserializationContext context) throws IOException {
        return gameWorldService.getUniquePointLocation(jsonParser.getValueAsString());
    }

}
