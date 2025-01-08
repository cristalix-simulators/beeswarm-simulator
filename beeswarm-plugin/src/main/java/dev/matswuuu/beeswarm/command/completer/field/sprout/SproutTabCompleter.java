package dev.matswuuu.beeswarm.command.completer.field.sprout;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.library.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.TabCompleter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@TabCompleter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutTabCompleter {

    Map<String, JsonObject> sproutsJson;

    @CompleterHandler
    public List<String> complete() {
        return List.copyOf(sproutsJson.keySet());
    }

}