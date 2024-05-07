package org.matswuuu.user.badge;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.bear.AbstractQuest;
import org.matswuuu.bear.Quest;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge extends AbstractQuest {

    BadgeType type;
    Map<Stats, Double> buff;

    public Badge(String name, String localizedName,
                 Map<Quest.Requirement, Map<String, Double>> allRequirements,
                 BadgeType type, Map<Stats, Double> buff) {
        super(name, localizedName, allRequirements);
        this.type = type;
        this.buff = buff;
    }

}
