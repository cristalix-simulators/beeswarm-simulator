package dev.matswuuu.beeswarm.command.completer.field;


import dev.matswuuu.beeswarm.field.Field;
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
public class FieldTabCompleter {

    Map<String, Field> fields;

    @CompleterHandler
    public List<String> complete() {
        return List.copyOf(fields.keySet());
    }

}