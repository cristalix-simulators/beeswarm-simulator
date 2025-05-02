package dev.matswuuu.beeswarm.booster.command.completer;

import dev.matswuuu.beeswarm.booster.Booster;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.booster.BoosterItem;
import dev.matswuuu.sprukkit.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.TabCompleter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@TabCompleter
@Component
public class BoosterTypeCompleter {

    @CompleterHandler
    public List<String> complete() {
        return Arrays.stream(Booster.Type.values())
                .map(Booster.Type::name)
                .collect(Collectors.toList());
    }

}
