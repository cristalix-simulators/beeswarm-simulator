package org.matswuuu.bear;

import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Bear extends AbstractBear {

    Map<String, JsonElement> quests;

    public Bear(String name, String localizedName, Map<String, JsonElement> quests) {
        super(name, localizedName);
        this.quests = quests;
    }

}
