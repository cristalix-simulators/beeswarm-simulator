package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.utils.number.DoubleRange;
import dev.matswuuu.beeswarm.utils.number.FloatRange;
import lombok.AccessLevel;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.GlobalSerializers;

import java.lang.reflect.InvocationTargetException;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatRange {

    String type;
    String name;
    FloatRange range;

    @SneakyThrows
    public Stat getStat() {
        var clazz = Stat.TYPE_MAP.get(type);
        var stat = (Stat) clazz.getDeclaredConstructor().newInstance();
        stat.setName(name);
        stat.setValue(range.random());
        return stat;
    }

}
