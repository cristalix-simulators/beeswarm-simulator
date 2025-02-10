package dev.matswuuu.beeswarm.mod.service.field;

import dev.matswuuu.beeswarm.mod.data.field.Field;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldService implements Manager {

    Map<String, Field> fields = new HashMap<>();

    public void addField(Field field) {
        fields.put(field.getName(), field);
    }

    public Field getField(String name) {
        return fields.get(name);
    }

}
