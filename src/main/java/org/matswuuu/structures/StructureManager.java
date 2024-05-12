package org.matswuuu.structures;

import lombok.val;
import org.matswuuu.field.Field;
import org.matswuuu.injection.Manager;
import org.matswuuu.structures.antaccessor.AntAccessor;
import org.matswuuu.structures.blender.Blender;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.structures.converter.InstantConverter;
import ru.cristalix.core.build.models.Point;

import javax.inject.Singleton;
import java.util.*;

@Singleton
public class StructureManager implements Manager {

    public Map<UUID, Structure> createStructure(Map.Entry<String, List<Point>> entry) {
        val key = entry.getKey();

        val structures = new HashMap<UUID, Structure>();
        for (val point : entry.getValue()) {
            val v3 = point.getV3();
            val structure = switch (key) {
                case "antaccesor" -> new AntAccessor(v3);
                case "blender" -> new Blender(v3);
                case "booster" -> new Booster(v3, Field.FieldColor.valueOf(point.getTag().toUpperCase()));
                case "converter" -> new InstantConverter(v3);
                default -> null;
            };

            if (structure != null) structures.put(UUID.randomUUID(), structure);
        }

        return structures;
    }

}
