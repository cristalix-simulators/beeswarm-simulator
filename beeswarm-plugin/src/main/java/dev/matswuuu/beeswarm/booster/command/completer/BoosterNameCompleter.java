package dev.matswuuu.beeswarm.booster.command.completer;

import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterItem;
import dev.matswuuu.sprukkit.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.TabCompleter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@TabCompleter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoosterNameCompleter {

    ItemService itemService;

    @CompleterHandler
    public List<String> complete() {
        return itemService.getItemNames().stream()
                .filter(itemName -> DonateBoosterItem.class.isAssignableFrom(
                        itemService.getJsonClass(itemName)))
                .collect(Collectors.toList());
    }

}
