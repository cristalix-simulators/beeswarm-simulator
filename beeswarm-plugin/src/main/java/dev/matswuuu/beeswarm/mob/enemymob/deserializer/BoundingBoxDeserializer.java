package dev.matswuuu.beeswarm.mob.enemymob.deserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Lazy, @Autowired})
public class BoundingBoxDeserializer extends JsonDeserializer<BoundingBox> {

    FieldService fieldService;
    GameWorldService gameWorldService;

    @Override
    public BoundingBox deserialize(JsonParser jsonParser,
                                   DeserializationContext context) throws IOException {
        var bb = jsonParser.getValueAsString();
        var field = fieldService.getField(bb);
        return field == null ? gameWorldService.getUniqueBoundingBox(bb) : field.getBb();
    }

}
