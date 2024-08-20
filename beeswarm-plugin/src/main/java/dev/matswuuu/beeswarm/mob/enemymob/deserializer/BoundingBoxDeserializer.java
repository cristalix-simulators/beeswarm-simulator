package dev.matswuuu.beeswarm.mob.enemymob.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import dev.matswuuu.sprukkit.library.util.boundingbox.PolygonBB;
import lombok.SneakyThrows;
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

        BoundingBox bb;
        if (field == null) {
            var bb1 = gameWorldService.getUniqueBoundingBox(bbName);
            var bbClass = bb1.getClass();

            if (bbClass == AxisAlignedBB.class) bb = ((AxisAlignedBB) bb1).clone().addMaxY(5);
            else if (bbClass == PolygonBB.class) bb = bb1;
            else throw new IllegalArgumentException("Unknown bb type: " + bbClass);
        } else {
            bb = field.getBoundingBox().addHeight(5);
        }

        return bb;
    }

}
