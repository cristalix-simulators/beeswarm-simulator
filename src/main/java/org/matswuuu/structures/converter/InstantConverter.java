package org.matswuuu.structures.converter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import lombok.Getter;
import lombok.val;
import org.matswuuu.annotations.ConfigDeserializer;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.StructureManager;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
public class InstantConverter extends Structure {
    public InstantConverter(int[] loc, String channel) {
        super(loc, channel, 15 * 60);
    }
}
