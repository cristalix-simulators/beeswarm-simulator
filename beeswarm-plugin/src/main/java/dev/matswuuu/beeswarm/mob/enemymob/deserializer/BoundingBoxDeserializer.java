package dev.matswuuu.beeswarm.mob.enemymob.deserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class BoundingBoxDeserializer extends StdDeserializer<BoundingBox> {

    protected BoundingBoxDeserializer() {
        super(BoundingBox.class);
    }

    @SneakyThrows
    @SuppressWarnings("unchecked")
    private <T> T getDependency(String name, DeserializationContext context) {
        return (T) context.findInjectableValue(name, null, null);
    }

    @Override
    public BoundingBox deserialize(JsonParser jsonParser,
                                   DeserializationContext context) throws IOException {
        FieldService fieldService = getDependency("fieldService", context);
        GameWorldService gameWorldService = getDependency("gameWorldService", context);
        var bbName = jsonParser.getValueAsString();
        var field = fieldService.getField(bbName);
        return field == null ?
                ((AxisAlignedBB) gameWorldService.getUniqueBoundingBox(bbName)).addMaxY(5) : field.getBb().addHeight(5);
    }

}
