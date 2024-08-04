package dev.matswuuu.beeswarm.command.debug;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.utils.IndexedHashMap;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Command(
        aliases = "itemdebug",
        permissions = "beeswarm.admin"
)
@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ItemNamesCommand {

    Map<String, Map.Entry<JsonObject, Class<?>>> itemsJson;

    @CommandHandler
    public void execute() {
        for (var name : itemsJson.keySet())
            System.out.println("public final String " + name.replace("-", "_").toUpperCase() + " = \"" + name + "\";");
    }

}
