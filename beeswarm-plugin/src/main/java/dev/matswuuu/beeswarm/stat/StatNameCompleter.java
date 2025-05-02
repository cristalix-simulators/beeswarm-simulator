package dev.matswuuu.beeswarm.stat;

import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.TabCompleter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@TabCompleter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatNameCompleter {

    StatService statService;

    @CompleterHandler
    public List<String> complete() {
        return List.copyOf(statService.getDefaultStatMap().keySet());
    }

}
